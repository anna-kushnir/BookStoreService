package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final BasketService basketService;

    @GetMapping("/client/{email}")
    @PreAuthorize("#email == authentication.name")
    public String getOrdersByClient(@PathVariable String email, Model model) {
        model.addAttribute("orders", orderService.getOrdersByClient(email));
        model.addAttribute("clientEmail", email);
        return "clients/client_orders";
    }

    @GetMapping("/employee/{email}")
    @PreAuthorize("#email == authentication.name")
    public String getOrdersByEmployee(@PathVariable String email, Model model) {
        model.addAttribute("orders", orderService.getOrdersByEmployee(email));
        model.addAttribute("employeeEmail", email);
        return "employees/employee_orders";
    }

    @GetMapping("/unconfirmed")
    public String getAllUnconfirmedOrders(Model model) {
        model.addAttribute("orders", orderService.getAllUnconfirmedOrders());
        return "employees/unconfirmed_orders";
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

        if (orderService.makeOrderFromBasket(clientEmail, basketItems)) {
            return "redirect:/orders/client/" + clientEmail + "?success";
        }
        return "redirect:/clients/" + clientEmail + "/basket?notEnoughFunds";
    }

    @PostMapping("/confirm")
    public String confirmOrder(@RequestParam String clientEmail,
                               @RequestParam("orderDate") String orderDateStr,
                               @RequestParam String employeeEmail) {
        LocalDateTime orderDate = LocalDateTime.parse(orderDateStr);
        orderService.confirmOrder(clientEmail, orderDate, employeeEmail);
        return "redirect:/orders/employee/" + employeeEmail;
    }
}
