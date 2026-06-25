package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final BasketService basketService;
    private final ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        return orderRepository.findAllByClientEmail(clientEmail)
                .stream()
                .map(o -> modelMapper.map(o, OrderDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        return orderRepository.findAllByEmployeeEmail(employeeEmail)
                .stream()
                .map(o -> modelMapper.map(o, OrderDTO.class))
                .toList();
    }

    @Override
    public List<OrderDTO> getAllUnconfirmedOrders() {
        return orderRepository.findAllByEmployeeIsNull()
                .stream()
                .map(o -> modelMapper.map(o, OrderDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public boolean makeOrderFromBasket(String clientEmail, List<BookItemDTO> basketItems) {
        BigDecimal totalPrice = basketService.countTotalPrice(basketItems);
        Client client = clientRepository.findByEmail(clientEmail).orElseThrow(() ->
                new NotFoundException("Client with email '" + clientEmail + "' not found"));
        BigDecimal clientBalance = client.getBalance();

        if (clientBalance == null || totalPrice.compareTo(clientBalance) > 0) {
            return false;
        }
        client.setBalance(clientBalance.subtract(totalPrice));
        clientRepository.save(client);

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail(clientEmail);
        orderDTO.setEmployeeEmail(null);
        orderDTO.setOrderDate(LocalDateTime.now());
        orderDTO.setPrice(totalPrice);
        orderDTO.setBookItems(basketItems);

        addOrder(orderDTO);
        basketService.clearBasket(clientEmail);
        return true;
    }

    @Override
    @Transactional
    public OrderDTO addOrder(OrderDTO orderDTO) {
        Order order = modelMapper.map(orderDTO, Order.class);

        order.setClient(clientRepository.findByEmail(orderDTO.getClientEmail()).orElseThrow(() ->
                new NotFoundException("Client with email '" + orderDTO.getClientEmail() + "' not found")));
        order.setEmployee(null);

        if (orderDTO.getBookItems() != null) {
            List<BookItem> items = orderDTO.getBookItems()
                    .stream()
                    .map(itemDto -> {
                        BookItem item = modelMapper.map(itemDto, BookItem.class);
                        item.setBook(bookRepository.findByName(itemDto.getBookName()).orElseThrow(() ->
                                new NotFoundException("Book with name '" + itemDto.getBookName() + "' not found")));
                        item.setOrder(order);
                        return item;
                    }).toList();
            order.setBookItems(items);

            return modelMapper.map(orderRepository.save(order), OrderDTO.class);
        }

        throw new NotFoundException("There is no items in the basket to make an order");
    }

    @Override
    public void confirmOrder(String clientEmail, LocalDateTime orderDate, String employeeEmail) {
        Order order = orderRepository.findByClientEmailAndOrderDate(clientEmail, orderDate)
                .orElseThrow(() -> new NotFoundException("Order with client email '" + clientEmail + "' and date '" + orderDate +"' not found"));

        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new NotFoundException("Employee with email '" + employeeEmail + "' not found"));

        order.setEmployee(employee);
        orderRepository.save(order);
    }
}
