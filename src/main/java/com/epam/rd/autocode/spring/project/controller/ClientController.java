package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final BasketService basketService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String getAllClients(@RequestParam(defaultValue = "0") int page,
                                Model model) {
        Pageable pageable = PageRequest.of(page, 3);
        Page<ClientDTO> clientPage = clientService.getAllClients(pageable);
        model.addAttribute("clients", clientPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clientPage.getTotalPages());
        return "clients/all_clients";
    }

    @GetMapping("/{email}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE') or #email == authentication.name")
    public String getClientByEmail(@PathVariable String email, Model model) {
        model.addAttribute("client", clientService.getClientByEmail(email));
        model.addAttribute("isBlocked", clientService.isClientBlocked(email));
        return "clients/client_profile";
    }

    @PostMapping("/{email}/edit")
    @PreAuthorize("#email == authentication.name")
    public String processEditClient(@PathVariable String email,
                                    @Valid @ModelAttribute("client") ClientDTO clientDTO,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "clients/client_profile";
        }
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
        List<BookItemDTO> basketItems = basketService.getBasketByClient(email);
        model.addAttribute("basketItems", basketItems);
        model.addAttribute("totalPrice", basketService.countTotalPrice(basketItems));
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
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String blockClient(@PathVariable String email) {
        clientService.blockClientByEmail(email);
        return "redirect:/clients/" + email;
    }

    @PostMapping("/{email}/unblock")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String unblockClient(@PathVariable String email) {
        clientService.unblockClientByEmail(email);
        return "redirect:/clients/" + email;
    }
}
