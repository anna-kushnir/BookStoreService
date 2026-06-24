package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @Override
    public Page<BookDTO> getAllBooks(String keyword, Pageable pageable) {
        Page<Book> bookPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            bookPage = bookRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            bookPage = bookRepository.findAll(pageable);
        }
        return bookPage.map(b -> modelMapper.map(b, BookDTO.class));
    }

    @Override
    public BookDTO getBookByName(String name) {
        return modelMapper.map(bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Book with name '" + name + "' not found")),
                BookDTO.class);
    }

    @Override
    public BookDTO updateBookByName(String name, BookDTO book) {
        Book existingBook = bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Book with name '" + name + "' not found"));

        existingBook.setGenre(book.getGenre());
        existingBook.setAgeGroup(book.getAgeGroup());
        existingBook.setPrice(book.getPrice());
        existingBook.setPublicationDate(book.getPublicationDate());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPages(book.getPages());
        existingBook.setCharacteristics(book.getCharacteristics());
        existingBook.setDescription(book.getDescription());
        existingBook.setLanguage(book.getLanguage());
        return modelMapper.map(bookRepository.save(existingBook), BookDTO.class);
    }

    @Override
    public void deleteBookByName(String name) {
        Book book = bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Book with name '" + name + "' not found"));

        bookRepository.delete(book);
    }

    @Override
    public BookDTO addBook(BookDTO book) {
        if (bookRepository.findByName(book.getName()).isPresent()) {
            throw new AlreadyExistException("Book with name '" + book.getName() + "' already exists");
        }
        return modelMapper.map(bookRepository.save(modelMapper.map(book, Book.class)), BookDTO.class);
    }
}
