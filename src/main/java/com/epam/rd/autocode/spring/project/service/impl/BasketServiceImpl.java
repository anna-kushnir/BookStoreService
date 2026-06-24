package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class BasketServiceImpl implements BasketService {

    private final BookRepository bookRepository;

    private final Map<String, List<BookItemDTO>> storage = new ConcurrentHashMap<>();

    @Override
    public void addBookToBasket(String clientEmail, String bookName, Integer quantity) {
        bookRepository.findByName(bookName)
                .orElseThrow(() -> new NotFoundException("Book with name '" + bookName + "' not found"));

        List<BookItemDTO> basket = storage.computeIfAbsent(clientEmail, k -> new ArrayList<>());

        for (BookItemDTO item : basket) {
            if (item.getBookName().equals(bookName)) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        basket.add(new BookItemDTO(bookName, quantity));
    }

    @Override
    public void changeQuantityInBasket(String clientEmail, String bookName, Integer quantity) {
        bookRepository.findByName(bookName)
                .orElseThrow(() -> new NotFoundException("Book with name '" + bookName + "' not found"));

        List<BookItemDTO> basket = storage.computeIfAbsent(clientEmail, k -> new ArrayList<>());

        for (BookItemDTO item : basket) {
            if (item.getBookName().equals(bookName)) {
                item.setQuantity(quantity);
                return;
            }
        }

        basket.add(new BookItemDTO(bookName, quantity));
    }

    @Override
    public void removeBookFromBasket(String clientEmail, String bookName) {
        List<BookItemDTO> basket = storage.get(clientEmail);
        if (basket != null) {
            basket.removeIf(item -> item.getBookName().equals(bookName));
        }
    }

    @Override
    public List<BookItemDTO> getBasketByClient(String clientEmail) {
        return storage.getOrDefault(clientEmail, new ArrayList<>());
    }

    @Override
    public BigDecimal countTotalPrice(List<BookItemDTO> basketItems) {
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (BookItemDTO item : basketItems) {
            Book book = bookRepository.findByName(item.getBookName()).orElseThrow(() ->
                    new NotFoundException("Book with name '" + item.getBookName() + "' not found"));
            totalPrice = totalPrice.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        return totalPrice;
    }

    @Override
    public void clearBasket(String clientEmail) {
        storage.remove(clientEmail);
    }
}
