package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceImplTest {

    @Mock private BookRepository bookRepository;

    @InjectMocks
    private BasketServiceImpl basketService;

    private Book book;

    private final String CLIENT_EMAIL = "test.client@email.com";
    private final String BOOK_NAME = "A Court of Thorns and Roses";

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setName(BOOK_NAME);
        book.setPrice(BigDecimal.valueOf(25));
    }

    @Test
    void addBookToBasket_BookNotFound_ThrowsNotFoundException() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 2));

        assertEquals("Book with name '" + BOOK_NAME + "' not found", exception.getMessage());
        verify(bookRepository, times(1)).findByName(BOOK_NAME);
    }

    @Test
    void addBookToBasket_NewBasket_AddsItemSuccessfully() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));

        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 2);

        List<BookItemDTO> basket = basketService.getBasketByClient(CLIENT_EMAIL);
        assertEquals(1, basket.size());
        assertEquals(BOOK_NAME, basket.get(0).getBookName());
        assertEquals(2, basket.get(0).getQuantity());
    }

    @Test
    void addBookToBasket_BasketNotEmpty_AddsItemSuccessfully() {
        String anotherBookName = "New Book";
        Book anotherBook = new Book();
        anotherBook.setName(anotherBookName);

        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        when(bookRepository.findByName(anotherBookName)).thenReturn(Optional.of(anotherBook));

        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 1);
        basketService.addBookToBasket(CLIENT_EMAIL, anotherBookName, 3);

        List<BookItemDTO> basket = basketService.getBasketByClient(CLIENT_EMAIL);
        assertEquals(2, basket.size());
        assertEquals(anotherBookName, basket.get(1).getBookName());
        assertEquals(3, basket.get(1).getQuantity());
    }

    @Test
    void addBookToBasket_ItemAlreadyExists_IncrementsQuantity() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 2);
        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 3);

        List<BookItemDTO> basket = basketService.getBasketByClient(CLIENT_EMAIL);
        assertEquals(1, basket.size());
        assertEquals(5, basket.get(0).getQuantity());
    }

    @Test
    void changeQuantityInBasket_BookNotFound_ThrowsNotFoundException() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> basketService.changeQuantityInBasket(CLIENT_EMAIL, BOOK_NAME, 5));
    }

    @Test
    void changeQuantityInBasket_ItemDoesNotExist_AddsNewItem() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));

        basketService.changeQuantityInBasket(CLIENT_EMAIL, BOOK_NAME, 4);

        List<BookItemDTO> basket = basketService.getBasketByClient(CLIENT_EMAIL);
        assertEquals(1, basket.size());
        assertEquals(4, basket.get(0).getQuantity());
    }

    @Test
    void changeQuantityInBasket_ItemExists_UpdatesQuantity() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 2);

        basketService.changeQuantityInBasket(CLIENT_EMAIL, BOOK_NAME, 10);

        List<BookItemDTO> basket = basketService.getBasketByClient(CLIENT_EMAIL);
        assertEquals(1, basket.size());
        assertEquals(10, basket.get(0).getQuantity()); // Стало 10, а не 12 (перезапис значення)
    }

    @Test
    void removeBookFromBasket_BasketDoesNotExist_DoesNothing() {
        assertDoesNotThrow(() -> basketService.removeBookFromBasket(CLIENT_EMAIL, BOOK_NAME));
    }

    @Test
    void removeBookFromBasket_ItemExists_RemovesSuccessfully() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 2);

        basketService.removeBookFromBasket(CLIENT_EMAIL, BOOK_NAME);

        List<BookItemDTO> basket = basketService.getBasketByClient(CLIENT_EMAIL);
        assertTrue(basket.isEmpty());
    }

    @Test
    void getBasketByClient_ClientDoesNotExist_ReturnsEmptyList() {
        List<BookItemDTO> result = basketService.getBasketByClient("nonexistent@test.com");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void countTotalPrice_EmptyList_ReturnsZero() {
        BigDecimal total = basketService.countTotalPrice(new ArrayList<>());

        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void countTotalPrice_BookNotFound_ThrowsNotFoundException() {
        List<BookItemDTO> items = List.of(new BookItemDTO(BOOK_NAME, 2));
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> basketService.countTotalPrice(items));
    }

    @Test
    void countTotalPrice_ValidItems_ReturnsCorrectPrice() {
        String book2Name = "New book";
        Book book2 = new Book();
        book2.setName(book2Name);
        book2.setPrice(BigDecimal.valueOf(30));

        List<BookItemDTO> items = List.of(
                new BookItemDTO(BOOK_NAME, 2),
                new BookItemDTO(book2Name, 3)
        );

        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        when(bookRepository.findByName(book2Name)).thenReturn(Optional.of(book2));

        BigDecimal total = basketService.countTotalPrice(items);

        assertEquals(0, BigDecimal.valueOf(140.00).compareTo(total));
    }

    @Test
    void clearBasket_Success() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));

        basketService.addBookToBasket(CLIENT_EMAIL, BOOK_NAME, 1);
        assertFalse(basketService.getBasketByClient(CLIENT_EMAIL).isEmpty());

        basketService.clearBasket(CLIENT_EMAIL);

        assertTrue(basketService.getBasketByClient(CLIENT_EMAIL).isEmpty());
    }
}