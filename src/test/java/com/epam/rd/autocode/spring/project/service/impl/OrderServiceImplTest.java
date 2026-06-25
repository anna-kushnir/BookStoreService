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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private BookRepository bookRepository;
    @Mock private BasketService basketService;
    @Mock private ModelMapper modelMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Client client;
    private Employee employee;
    private Order order;
    private OrderDTO orderDTO;

    private BookItemDTO bookItemDTO;
    private BookItem bookItem;
    private Book book;

    private final String CLIENT_EMAIL = "test.client@email.com";
    private final String EMPLOYEE_EMAIL = "test.employee@email.com";
    private final String BOOK_NAME = "A Court of Thorns and Roses";
    private final LocalDateTime ORDER_DATE = LocalDateTime.of(2026, 6, 20, 12, 0);

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(CLIENT_EMAIL);
        client.setBalance(BigDecimal.valueOf(100));

        employee = new Employee();
        employee.setEmail(EMPLOYEE_EMAIL);

        book = new Book();
        book.setName(BOOK_NAME);
        book.setPrice(BigDecimal.valueOf(25));

        order = new Order();
        order.setId(1L);
        order.setClient(client);
        order.setOrderDate(ORDER_DATE);
        order.setPrice(BigDecimal.valueOf(25));

        bookItemDTO = new BookItemDTO(BOOK_NAME, 1);
        bookItem = new BookItem();
        bookItem.setBook(book);
        bookItem.setOrder(order);

        orderDTO = new OrderDTO();
        orderDTO.setClientEmail(CLIENT_EMAIL);
        orderDTO.setEmployeeEmail(null);
        orderDTO.setOrderDate(ORDER_DATE);
        orderDTO.setPrice(BigDecimal.valueOf(25));
        orderDTO.setBookItems(List.of(bookItemDTO));
    }

    @Test
    void getOrdersByClient_ShouldReturnMappedOrderDTOs() {
        when(orderRepository.findAllByClientEmail(CLIENT_EMAIL)).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getOrdersByClient(CLIENT_EMAIL);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(CLIENT_EMAIL, result.get(0).getClientEmail());
        verify(orderRepository, times(1)).findAllByClientEmail(CLIENT_EMAIL);
    }

    @Test
    void getOrdersByEmployee_ShouldReturnMappedOrderDTOs() {
        when(orderRepository.findAllByEmployeeEmail(EMPLOYEE_EMAIL)).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getOrdersByEmployee(EMPLOYEE_EMAIL);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findAllByEmployeeEmail(EMPLOYEE_EMAIL);
    }

    @Test
    void getAllUnconfirmedOrders_ShouldReturnMappedOrderDTOs() {
        when(orderRepository.findAllByEmployeeIsNull()).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getAllUnconfirmedOrders();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findAllByEmployeeIsNull();
    }

    @Test
    void makeOrderFromBasket_ClientNotFound_ThrowsNotFoundException() {
        List<BookItemDTO> basket = List.of(bookItemDTO);
        when(basketService.countTotalPrice(basket)).thenReturn(BigDecimal.valueOf(25));
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> orderService.makeOrderFromBasket(CLIENT_EMAIL, basket));

        assertEquals("Client with email '" + CLIENT_EMAIL + "' not found", exception.getMessage());
        verify(clientRepository, never()).save(any());
    }

    @Test
    void makeOrderFromBasket_ClientBalanceNull_ShouldReturnFalse() {
        List<BookItemDTO> basket = List.of(bookItemDTO);
        client.setBalance(null);
        when(basketService.countTotalPrice(basket)).thenReturn(BigDecimal.valueOf(25));
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));

        boolean result = orderService.makeOrderFromBasket(CLIENT_EMAIL, basket);

        assertFalse(result);
        verify(clientRepository, never()).save(any());
    }

    @Test
    void makeOrderFromBasket_InsufficientFunds_ShouldReturnFalse() {
        List<BookItemDTO> basket = List.of(bookItemDTO);
        client.setBalance(BigDecimal.valueOf(10));
        when(basketService.countTotalPrice(basket)).thenReturn(BigDecimal.valueOf(25));
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));

        boolean result = orderService.makeOrderFromBasket(CLIENT_EMAIL, basket);

        assertFalse(result);
        verify(clientRepository, never()).save(any());
    }

    @Test
    void makeOrderFromBasket_Success_ShouldReturnTrue() {
        List<BookItemDTO> basket = List.of(bookItemDTO);
        BigDecimal totalPrice = BigDecimal.valueOf(25);

        when(basketService.countTotalPrice(basket)).thenReturn(totalPrice);
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));

        when(modelMapper.map(any(OrderDTO.class), eq(Order.class))).thenReturn(order);
        when(modelMapper.map(any(BookItemDTO.class), eq(BookItem.class))).thenReturn(bookItem);
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        when(orderRepository.save(order)).thenReturn(order);
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        boolean result = orderService.makeOrderFromBasket(CLIENT_EMAIL, basket);

        assertTrue(result);
        assertEquals(BigDecimal.valueOf(75), client.getBalance());
        verify(clientRepository, times(1)).save(client);
        verify(basketService, times(1)).clearBasket(CLIENT_EMAIL);
    }

    @Test
    void addOrder_ClientNotFound_ThrowsNotFoundException() {
        when(modelMapper.map(orderDTO, Order.class)).thenReturn(order);
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> orderService.addOrder(orderDTO));

        assertEquals("Client with email '" + CLIENT_EMAIL + "' not found", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_BookItemNotFound_ThrowsNotFoundException() {
        when(modelMapper.map(orderDTO, Order.class)).thenReturn(order);
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(modelMapper.map(bookItemDTO, BookItem.class)).thenReturn(bookItem);
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> orderService.addOrder(orderDTO));

        assertEquals("Book with name '" + BOOK_NAME + "' not found", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_BookItemsEmpty_ThrowsNotFoundException() {
        orderDTO.setBookItems(null);
        when(modelMapper.map(orderDTO, Order.class)).thenReturn(order);
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> orderService.addOrder(orderDTO));

        assertEquals("There is no items in the basket to make an order", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_Success() {
        when(modelMapper.map(orderDTO, Order.class)).thenReturn(order);
        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));
        when(modelMapper.map(bookItemDTO, BookItem.class)).thenReturn(bookItem);
        when(bookRepository.findByName(BOOK_NAME)).thenReturn(Optional.of(book));
        when(orderRepository.save(order)).thenReturn(order);
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        OrderDTO result = orderService.addOrder(orderDTO);

        assertNotNull(result);
        assertEquals(CLIENT_EMAIL, result.getClientEmail());
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void confirmOrder_OrderNotFound_ThrowsNotFoundException() {
        when(orderRepository.findByClientEmailAndOrderDate(CLIENT_EMAIL, ORDER_DATE))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> orderService.confirmOrder(CLIENT_EMAIL, ORDER_DATE, EMPLOYEE_EMAIL));

        assertEquals("Order with client email '" + CLIENT_EMAIL + "' and date '" + ORDER_DATE + "' not found", exception.getMessage());
        verify(employeeRepository, never()).findByEmail(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void confirmOrder_EmployeeNotFound_ThrowsNotFoundException() {
        when(orderRepository.findByClientEmailAndOrderDate(CLIENT_EMAIL, ORDER_DATE))
                .thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail(EMPLOYEE_EMAIL)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> orderService.confirmOrder(CLIENT_EMAIL, ORDER_DATE, EMPLOYEE_EMAIL));

        assertEquals("Employee with email '" + EMPLOYEE_EMAIL + "' not found", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void confirmOrder_Success() {
        when(orderRepository.findByClientEmailAndOrderDate(CLIENT_EMAIL, ORDER_DATE))
                .thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail(EMPLOYEE_EMAIL)).thenReturn(Optional.of(employee));

        assertDoesNotThrow(() -> orderService.confirmOrder(CLIENT_EMAIL, ORDER_DATE, EMPLOYEE_EMAIL));

        assertEquals(employee, order.getEmployee());
        verify(orderRepository, times(1)).save(order);
    }
}