package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock private ClientRepository clientRepository;
    @Mock private EmployeeRepository employeeRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private final String TEST_EMAIL = "test@example.com";
    private final String TEST_PASSWORD = "securePass123!";

    private Client client;
    private Employee employee;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(TEST_EMAIL);
        client.setPassword(TEST_PASSWORD);

        employee = new Employee();
        employee.setEmail(TEST_EMAIL);
        employee.setPassword(TEST_PASSWORD);
    }

    @Test
    void loadUserByUsername_ClientExists_ShouldReturnUserDetailsWithCustomerRole() {
        when(clientRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(client));

        UserDetails userDetails = userDetailsService.loadUserByUsername(TEST_EMAIL);

        assertNotNull(userDetails);
        assertEquals(TEST_EMAIL, userDetails.getUsername());
        assertEquals(TEST_PASSWORD, userDetails.getPassword());

        boolean hasCustomerRole = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_CUSTOMER"));

        assertTrue(hasCustomerRole);
        verify(clientRepository, times(1)).findByEmail(TEST_EMAIL);
        verifyNoInteractions(employeeRepository);
    }

    @Test
    void loadUserByUsername_ClientDoesNotExistAndEmployeeIsAdmin_ShouldReturnUserDetailsWithAdminRole() {
        employee.setId(1L);
        when(clientRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(employee));

        UserDetails userDetails = userDetailsService.loadUserByUsername(TEST_EMAIL);

        assertNotNull(userDetails);
        assertEquals(TEST_EMAIL, userDetails.getUsername());
        assertEquals(TEST_PASSWORD, userDetails.getPassword());

        boolean hasAdminRole = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        assertTrue(hasAdminRole);
        verify(clientRepository, times(1)).findByEmail(TEST_EMAIL);
        verify(employeeRepository, times(1)).findByEmail(TEST_EMAIL);
    }

    @Test
    void loadUserByUsername_ClientDoesNotExistAndEmployeeIsRegular_ReturnsUserDetailsWithEmployeeRole() {
        employee.setId(2L);
        when(clientRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(employee));

        UserDetails userDetails = userDetailsService.loadUserByUsername(TEST_EMAIL);

        assertNotNull(userDetails);
        assertEquals(TEST_EMAIL, userDetails.getUsername());
        assertEquals(TEST_PASSWORD, userDetails.getPassword());

        boolean hasEmployeeRole = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_EMPLOYEE"));

        assertTrue(hasEmployeeRole);
        verify(clientRepository, times(1)).findByEmail(TEST_EMAIL);
        verify(employeeRepository, times(1)).findByEmail(TEST_EMAIL);
    }

    @Test
    void loadUserByUsername_UserNotFound_ThrowsUsernameNotFoundException() {
        when(clientRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(TEST_EMAIL));

        assertEquals("User with email '" + TEST_EMAIL + "' not found", exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(TEST_EMAIL);
        verify(employeeRepository, times(1)).findByEmail(TEST_EMAIL);
    }
}