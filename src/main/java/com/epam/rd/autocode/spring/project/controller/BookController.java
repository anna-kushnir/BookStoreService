package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final ClientService clientService;

    @GetMapping
    public String getAllBooks(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "asc") String sort,
                              Model model) {
        Sort sorting = sort.equalsIgnoreCase("desc")
                ? Sort.by("price").descending()
                : Sort.by("price").ascending();

        Pageable pageable = PageRequest.of(page, 3, sorting);
        Page<BookDTO> bookPage = bookService.getAllBooks(keyword, pageable);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);

        return "books/all_books";
    }

    @GetMapping("/{name}")
    public String getBookByName(@PathVariable String name, Model model, @AuthenticationPrincipal String email) {
        model.addAttribute("book", bookService.getBookByName(name));
        model.addAttribute("isBlocked", clientService.isClientBlocked(email));
        return "books/book_details";
    }

    @GetMapping("/{name}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String editBookForm(@PathVariable String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "books/edit_book";
    }

    @PostMapping("/{name}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String processEditBook(@PathVariable String name,
                                  @Valid @ModelAttribute("book") BookDTO bookDTO,
                                  BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "books/edit_book";
        }
        bookService.updateBookByName(name, bookDTO);
        return "redirect:/books/" + name;
    }

    @PostMapping("/{name}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }

    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String addBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        return "books/add_book";
    }

    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String processAddBook(@Valid @ModelAttribute("book") BookDTO bookDTO,
                                 BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "books/add_book";
        }
        try {
            bookService.addBook(bookDTO);
            return "redirect:/books";
        } catch (AlreadyExistException e) {
            return "redirect:/books/add?alreadyExists";
        }
    }
}
