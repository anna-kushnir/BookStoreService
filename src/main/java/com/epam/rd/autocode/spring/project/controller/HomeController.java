package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ClientService clientService;

    @GetMapping("/")
    public String homePage() {
        return "redirect:/books";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("client", new ClientDTO());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute("client") ClientDTO clientDTO) {
        try {
            clientService.addClient(clientDTO);
            return "redirect:/login?success";
        } catch (AlreadyExistException e) {
            return "redirect:/register?alreadyExists";
        } catch (Exception e) {
            return "redirect:/register?error";
        }
    }
}
