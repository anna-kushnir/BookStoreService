package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final BasketService basketService;

    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String getAllClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "clients/all_clients";
    }

    @GetMapping("/{email}")
    @PreAuthorize("hasRole('EMPLOYEE') or #email == authentication.name")
    public String getClientByEmail(@PathVariable String email, Model model) {
        model.addAttribute("client", clientService.getClientByEmail(email));
        model.addAttribute("isBlocked", clientService.isClientBlocked(email));
        return "clients/client_profile";
    }

    @PostMapping("/{email}/edit")
    @PreAuthorize("#email == authentication.name")
    public String processEditClient(@PathVariable String email,
                                    @ModelAttribute("client") ClientDTO clientDTO) {
        clientService.updateClientByEmail(email, clientDTO);
        return "redirect:/clients/" + email;
    }

    @PostMapping("/{email}/delete")
    @PreAuthorize("hasRole('CUSTOMER') and #email == authentication.name")
    public String deleteClient(@PathVariable String email) {
        clientService.deleteClientByEmail(email);
        basketService.clearBasket(email);
        return "redirect:/login?logout";
    }

    // BASKET MANIPULATIONS

    @GetMapping("/{email}/basket")
    @PreAuthorize("#email == authentication.name")
    public String getClientBasket(@PathVariable String email, Model model) {
        if (clientService.isClientBlocked(email)) {
            return "redirect:/books?blockedError";
        }
        model.addAttribute("basketItems", basketService.getBasketByClient(email));
        model.addAttribute("clientEmail", email);
        return "clients/basket";
    }

    @PostMapping("/{email}/basket/add")
    @PreAuthorize("#email == authentication.name")
    public String addToBasket(@PathVariable String email,
                            @RequestParam String bookName,
                            @RequestParam Integer quantity) {
        if (clientService.isClientBlocked(email)) {
            return "redirect:/books?blockedError";
        }
        basketService.addBookToBasket(email, bookName, quantity);
        return "redirect:/clients/" + email + "/basket";
    }

    @PostMapping("/{email}/basket/changeQuantity")
    @PreAuthorize("#email == authentication.name")
    public String changeQuantityInBasket(@PathVariable String email,
                              @RequestParam String bookName,
                              @RequestParam Integer quantity) {
        if (clientService.isClientBlocked(email)) {
            return "redirect:/books?blockedError";
        }
        basketService.changeQuantityInBasket(email, bookName, quantity);
        return "redirect:/clients/" + email + "/basket";
    }

    @PostMapping("/{email}/basket/remove")
    @PreAuthorize("#email == authentication.name")
    public String removeFromBasket(@PathVariable String email,
                                   @RequestParam String bookName) {
        if (clientService.isClientBlocked(email)) {
            return "redirect:/books?blockedError";
        }
        basketService.removeBookFromBasket(email, bookName);
        return "redirect:/clients/" + email + "/basket";
    }

    // BLOCKING BY EMPLOYEES

    @PostMapping("/{email}/block")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String blockClient(@PathVariable String email) {
        clientService.blockClientByEmail(email);
        return "redirect:/clients/" + email;
    }

    @PostMapping("/{email}/unblock")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String unblockClient(@PathVariable String email) {
        clientService.unblockClientByEmail(email);
        return "redirect:/clients/" + email;
    }
}
