package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock private BookRepository bookRepository;
    @Mock private ModelMapper modelMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book book;
    private BookDTO bookDTO;
    private final String BOOK_NAME = "A Court of Thorns and Roses";

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setId(1L);
        book.setName(BOOK_NAME);
        book.setGenre("Fantasy");
        book.setAgeGroup(AgeGroup.ADULT);
        book.setPrice(BigDecimal.valueOf(25));
        book.setPublicationDate(LocalDate.of(2010, 10, 10));
        book.setAuthor("Sara J. Maas");
        book.setPages(555);
        book.setCharacteristics("Like new, softcover");
        book.setDescription("Very interesting book");
        book.setLanguage(Language.ENGLISH);

        bookDTO = new BookDTO();
        bookDTO.setName(BOOK_NAME);
        bookDTO.setGenre("Fantasy");
        bookDTO.setAgeGroup(AgeGroup.ADULT);
        bookDTO.setPrice(BigDecimal.valueOf(25));
        bookDTO.setPublicationDate(LocalDate.of(2010, 10, 10));
        bookDTO.setAuthor("Sara J. Maas");
        bookDTO.setPages(555);
        bookDTO.setCharacteristics("Like new, softcover");
        bookDTO.setDescription("Very interesting book");
        bookDTO.setLanguage(Language.ENGLISH);
    }

    @Test
    void getAllBooks_WithValidKeyword_ShouldReturnFilteredPage() {
        String keyword = "court";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(Collections.singletonList(book));

        when(bookRepository.findByNameContainingIgnoreCase(keyword, pageable)).thenReturn(bookPage);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getAllBooks(keyword, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(BOOK_NAME, result.getContent().get(0).getName());
        verify(bookRepository, times(1)).findByNameContainingIgnoreCase(keyword, pageable);
        verify(bookRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void getAllBooks_WithNullKeyword_ShouldReturnAllBooks() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(Collections.singletonList(book));

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getAllBooks(null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(bookRepository, times(1)).findAll(pageable);
        verify(bookRepository, never()).findByNameContainingIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void getAllBooks_WithEmptyKeyword_ShouldReturnAllBooks() {
        String keyword = "     ";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(Collections.singletonList(book));

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getAllBooks(keyword, pageable);

        assertNotNull(result);
        verify(bookRepository, times(1)).findAll(pageable);
        verify(bookRepository, never()).findByNameContainingIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void getBookByName_Success() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.getBookByName(BOOK_NAME);

        assertNotNull(result);
        assertEquals(BOOK_NAME, result.getName());
        verify(bookRepository, times(1)).findByName(BOOK_NAME);
    }

    @Test
    void getBookByName_ThrowsNotFoundException() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> bookService.getBookByName(BOOK_NAME));

        assertEquals("Book with name '" + BOOK_NAME + "' not found", exception.getMessage());
        verify(bookRepository, times(1)).findByName(BOOK_NAME);
        verifyNoInteractions(modelMapper);
    }

    @Test
    void updateBookByName_Success() {
        BookDTO updatedInfo = new BookDTO();
        updatedInfo.setGenre("Science");
        updatedInfo.setAgeGroup(AgeGroup.TEEN);
        updatedInfo.setPrice(BigDecimal.valueOf(23.99));
        updatedInfo.setPublicationDate(LocalDate.now());
        updatedInfo.setAuthor("Rebecca Yarross");
        updatedInfo.setPages(350);
        updatedInfo.setLanguage(Language.UKRAINIAN);

        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(updatedInfo);

        BookDTO result = bookService.updateBookByName(BOOK_NAME, updatedInfo);

        assertNotNull(result);
        assertEquals("Science", result.getGenre());
        assertEquals("Rebecca Yarross", result.getAuthor());
        verify(bookRepository, times(1)).findByName(BOOK_NAME);
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void updateBookByName_ThrowsNotFoundException() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.updateBookByName(BOOK_NAME, bookDTO));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void deleteBookByName_Success() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));

        assertDoesNotThrow(() -> bookService.deleteBookByName(BOOK_NAME));

        verify(bookRepository, times(1)).findByName(BOOK_NAME);
        verify(bookRepository, times(1)).delete(book);
    }

    @Test
    void deleteBookByName_ThrowsNotFoundException() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.deleteBookByName(BOOK_NAME));
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void addBook_Success() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());
        when(modelMapper.map(bookDTO, Book.class)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.addBook(bookDTO);

        assertNotNull(result);
        assertEquals(BOOK_NAME, result.getName());
        verify(bookRepository, times(1)).findByName(BOOK_NAME);
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void addBook_ThrowsAlreadyExistException() {
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));

        AlreadyExistException exception = assertThrows(AlreadyExistException.class,
                () -> bookService.addBook(bookDTO));

        assertEquals("Book with name '" + BOOK_NAME + "' already exists", exception.getMessage());
        verify(bookRepository, times(1)).findByName(BOOK_NAME);
        verify(bookRepository, never()).save(any(Book.class));
    }
}