package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;

import java.util.List;

public interface BasketService {
    void addBookToBasket(String clientEmail, String bookName, Integer quantity);

    void changeQuantityInBasket(String clientEmail, String bookName, Integer quantity);

    void removeBookFromBasket(String clientEmail, String bookName);

    List<BookItemDTO> getBasketByClient(String clientEmail);

    void clearBasket(String clientEmail);
}
