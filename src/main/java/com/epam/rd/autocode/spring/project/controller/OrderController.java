package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final BasketService basketService;
    private final BookService bookService;

    @GetMapping("/client/{email}")
    @PreAuthorize("hasRole('EMPLOYEE') or #email == authentication.name")
    public String getOrdersByClient(@PathVariable String email, Model model) {
        model.addAttribute("orders", orderService.getOrdersByClient(email));
        model.addAttribute("clientEmail", email);
        return "clients/client_orders";
    }

    @GetMapping("/employee/{email}")
    public String getOrdersByEmployee(@PathVariable String email, Model model) {
        model.addAttribute("orders", orderService.getOrdersByEmployee(email));
        return "employees/employee_orders";
    }

    @PostMapping("/checkout")
    public String submitOrderFromBasket(@RequestParam String clientEmail) {
        if (clientService.isClientBlocked(clientEmail)) {
            return "redirect:/books?blockedError";
        }

        List<BookItemDTO> basketItems = basketService.getBasketByClient(clientEmail);
        if (basketItems.isEmpty()) {
            return "redirect:/clients/" + clientEmail + "/basket?emptyError";
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        for (BookItemDTO item : basketItems) {
            BookDTO book = bookService.getBookByName(item.getBookName());
            totalPrice = totalPrice.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail(clientEmail);
        orderDTO.setEmployeeEmail(null);
        orderDTO.setOrderDate(LocalDateTime.now());
        orderDTO.setPrice(totalPrice);
        orderDTO.setBookItems(basketItems);

        orderService.addOrder(orderDTO);
        basketService.clearBasket(clientEmail);

        return "redirect:/orders/client/" + clientEmail + "?success";
    }

    @PostMapping("/{id}/confirm")
    public String confirmOrder(@PathVariable Long id,
                               @RequestParam String employeeEmail) {
        orderService.confirmOrder(id, employeeEmail);
        return "redirect:/orders/employee/" + employeeEmail;
    }
}
