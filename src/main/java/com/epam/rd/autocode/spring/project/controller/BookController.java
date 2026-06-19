package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final ClientService clientService;

    @GetMapping
    public String getAllBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "books/all_books";
    }

    @GetMapping("/{name}")
    public String getBookByName(@PathVariable String name, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("book", bookService.getBookByName(name));
        model.addAttribute("isBlocked", clientService.isClientBlocked(userDetails.getUsername()));
        return "books/book_details";
    }

    @GetMapping("/{name}/edit")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String editBookForm(@PathVariable String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "books/edit_book";
    }

    @PostMapping("/{name}/edit")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String processEditBook(@PathVariable String name,
                                  @ModelAttribute("book") BookDTO bookDTO) {
        bookService.updateBookByName(name, bookDTO);
        return "redirect:/books/" + name;
    }

    @PostMapping("/{name}/delete")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String addBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        return "books/add_book";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String processAddBook(@ModelAttribute("book") BookDTO bookDTO) {
        bookService.addBook(bookDTO);
        return "redirect:/books";
    }
}
