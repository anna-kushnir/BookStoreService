package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;

import java.math.BigDecimal;
import java.util.List;

public interface BasketService {
    void addBookToBasket(String clientEmail, String bookName, Integer quantity);

    void changeQuantityInBasket(String clientEmail, String bookName, Integer quantity);

    void removeBookFromBasket(String clientEmail, String bookName);

    List<BookItemDTO> getBasketByClient(String clientEmail);

    BigDecimal countTotalPrice(List<BookItemDTO> basketItems);

    void clearBasket(String clientEmail);
}
