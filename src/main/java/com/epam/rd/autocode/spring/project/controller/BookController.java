package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    @GetMapping
    public String getBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "all_books";
    }

    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        return "add_book";
    }

    @PostMapping("/add")
    public String processAddBook(@ModelAttribute("book") BookDTO bookDTO) {
        bookService.addBook(bookDTO);
        return "redirect:/books";
    }

    @GetMapping("/{name}")
    public String getBookByName(@PathVariable("name") String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "book_details";
    }

    @GetMapping("/{name}/edit")
    public String editBookForm(@PathVariable("name") String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "edit_book";
    }

    @PostMapping("/{name}/edit")
    public String processEditBook(@PathVariable("name") String name, @ModelAttribute("book") BookDTO bookDTO) {
        bookService.updateBookByName(name, bookDTO);
        return "redirect:/books/" + name;
    }

    @PostMapping("/{name}/delete")
    public String deleteBook(@PathVariable("name") String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }
}
