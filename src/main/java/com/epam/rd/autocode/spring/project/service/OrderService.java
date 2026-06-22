package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;

import java.time.LocalDateTime;
import java.util.*;

public interface OrderService {

    List<OrderDTO> getOrdersByClient(String clientEmail);

    List<OrderDTO> getOrdersByEmployee(String employeeEmail);

    List<OrderDTO> getAllUnconfirmedOrders();

    OrderDTO addOrder(OrderDTO order);

    void confirmOrder(String clientEmail, LocalDateTime orderDate, String employeeEmail);
}
