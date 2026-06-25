package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.jwt.JwtUtils;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private BookService bookService;
    @MockBean private ClientService clientService;

    @MockBean private UserDetailsService userDetailsService;
    @MockBean private AuthenticationManager authenticationManager;
    @MockBean private JwtUtils jwtUtils;

    private BookDTO sampleBook;
    private Page<BookDTO> bookPage;
    private UsernamePasswordAuthenticationToken authenticatedUserToken;

    private final String TEST_EMAIL = "client@test.com";

    @BeforeEach
    void setUp() {
        sampleBook = new BookDTO();
        sampleBook.setName("Test-Book-Name");
        sampleBook.setPrice(BigDecimal.valueOf(45.00));

        bookPage = new PageImpl<>(List.of(sampleBook), PageRequest.of(0, 3), 1);

        authenticatedUserToken = new UsernamePasswordAuthenticationToken(
                TEST_EMAIL,
                "password",
                AuthorityUtils.createAuthorityList("ROLE_CUSTOMER")
        );
    }

    @Test
    void getAllBooks_WithEmptySort_ShouldApplyDefaultPagination() throws Exception {
        when(bookService.getAllBooks(eq("test"), any(Pageable.class))).thenReturn(bookPage);

        mockMvc.perform(get("/books")
                        .with(authentication(authenticatedUserToken))
                        .param("page", "0")
                        .param("keyword", "test")
                        .param("sort", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("books/all_books"))
                .andExpect(model().attribute("books", bookPage.getContent()))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalPages", 1))
                .andExpect(model().attribute("keyword", "test"))
                .andExpect(model().attribute("sort", ""));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookService).getAllBooks(eq("test"), pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertEquals(0, capturedPageable.getPageNumber());
        assertEquals(3, capturedPageable.getPageSize());
        assertTrue(capturedPageable.getSort().isUnsorted());
    }

    @Test
    void getAllBooks_WithSortDesc_ShouldApplyDescendingPriceSort() throws Exception {
        when(bookService.getAllBooks(isNull(), any(Pageable.class))).thenReturn(bookPage);

        mockMvc.perform(get("/books")
                        .with(authentication(authenticatedUserToken))
                        .param("sort", "desc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "desc"));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookService).getAllBooks(isNull(), pageableCaptor.capture());

        Sort sort = pageableCaptor.getValue().getSort();
        assertTrue(sort.getOrderFor("price").isDescending());
    }

    @Test
    void getAllBooks_WithSortAsc_ShouldApplyAscendingPriceSort() throws Exception {
        when(bookService.getAllBooks(isNull(), any(Pageable.class))).thenReturn(bookPage);

        mockMvc.perform(get("/books")
                        .with(authentication(authenticatedUserToken))
                        .param("sort", "asc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "asc"));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookService).getAllBooks(isNull(), pageableCaptor.capture());

        Sort sort = pageableCaptor.getValue().getSort();
        assertTrue(sort.getOrderFor("price").isAscending());
    }

    @Test
    void getBookByName_ShouldReturnDetailsAndBlockedStatus() throws Exception {
        String bookName = "Test-Book-Name";
        String userEmail = "client@test.com";

        when(bookService.getBookByName(bookName)).thenReturn(sampleBook);
        when(clientService.isClientBlocked(userEmail)).thenReturn(true);

        mockMvc.perform(get("/books/{name}", bookName)
                        .with(authentication(authenticatedUserToken)))
                .andExpect(status().isOk())
                .andExpect(view().name("books/book_details"))
                .andExpect(model().attribute("book", sampleBook))
                .andExpect(model().attribute("isBlocked", true));

        verify(clientService, times(1)).isClientBlocked(TEST_EMAIL);
    }

    @Test
    void editBookForm_ReturnsEditViewWithBook() throws Exception {
        String bookName = "New-Name";
        when(bookService.getBookByName(bookName)).thenReturn(sampleBook);

        mockMvc.perform(get("/books/{name}/edit", bookName)
                        .with(authentication(authenticatedUserToken)))
                .andExpect(status().isOk())
                .andExpect(view().name("books/edit_book"))
                .andExpect(model().attribute("book", sampleBook));
    }

    @Test
    void processEditBook_WithValidationErrors_ShouldReturnFormView() throws Exception {
        mockMvc.perform(post("/books/{name}/edit", "New-Name")
                        .with(authentication(authenticatedUserToken))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("books/edit_book"));

        verify(bookService, never()).updateBookByName(any(), any());
    }
}