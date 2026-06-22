package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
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
        }

        return modelMapper.map(orderRepository.save(order), OrderDTO.class);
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
