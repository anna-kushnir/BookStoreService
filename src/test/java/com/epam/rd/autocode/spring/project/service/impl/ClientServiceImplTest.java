package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientServiceImplTest {

    @Mock private ClientRepository clientRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private ModelMapper modelMapper = new ModelMapper();
    @Mock private BasketService basketService;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private ClientDTO clientDTO;
    private final String EMAIL = "test.client@email.com";

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(EMAIL);
        client.setPassword("encodedPassword");

        clientDTO = new ClientDTO();
        clientDTO.setEmail(EMAIL);
        clientDTO.setPassword("rawPass123!");
    }

    @Test
    void getAllClients_ShouldReturnPageOfClientDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Client> clientPage = new PageImpl<>(Collections.singletonList(client));

        when(clientRepository.findAll(pageable)).thenReturn(clientPage);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        Page<ClientDTO> result = clientService.getAllClients(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(EMAIL, result.getContent().get(0).getEmail());
        verify(clientRepository, times(1)).findAll(pageable);
    }

    @Test
    void getClientByEmail_Success() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.getClientByEmail(EMAIL);

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        verify(clientRepository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void getClientByEmail_ThrowsNotFoundException() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> clientService.getClientByEmail(EMAIL));
        assertEquals("Client with email '" + EMAIL + "' not found", exception.getMessage());
        verify(clientRepository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void checkClientPresence_Success() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));

        assertDoesNotThrow(() -> clientService.checkClientPresence(EMAIL));
        verify(clientRepository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void checkClientPresence_ThrowsNotFoundException() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.checkClientPresence(EMAIL));
        verify(clientRepository, times(1)).findByEmail(EMAIL);
    }

    @Test
    void updateClientByEmail_Success() {
        ClientDTO updateInfo = new ClientDTO();
        updateInfo.setName("New Name");
        updateInfo.setBalance(BigDecimal.valueOf(100));

        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(updateInfo);

        ClientDTO result = clientService.updateClientByEmail(EMAIL, updateInfo);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals(BigDecimal.valueOf(100), result.getBalance());
        verify(clientRepository, times(1)).save(client);
    }

    @Test
    void updateClientByEmail_ThrowsNotFoundException() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.updateClientByEmail(EMAIL, clientDTO));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void deleteClientByEmail_Success() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));

        clientService.deleteClientByEmail(EMAIL);
        verify(clientRepository, times(1)).delete(client);
    }

    @Test
    void deleteClientByEmail_ThrowsNotFoundException() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.deleteClientByEmail(EMAIL));
        verify(clientRepository, never()).delete(any());
    }

    @Test
    void addClient_ThrowsAlreadyExistException_WhenClientEmailExists() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));

        assertThrows(AlreadyExistException.class, () -> clientService.addClient(clientDTO));
        verify(employeeRepository, never()).findByEmail(any());
    }

    @Test
    void addClient_ThrowsAlreadyExistException_WhenEmployeeEmailExists() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.of(new Employee()));

        assertThrows(AlreadyExistException.class, () -> clientService.addClient(clientDTO));
    }

    @Test
    void addClient_Success_AsFirstUser_ShouldSaveEmployeeAndReturnNull() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(clientDTO.getPassword())).thenReturn("encodedPassword");
        when(modelMapper.map(clientDTO, Client.class)).thenReturn(client);

        when(clientRepository.count()).thenReturn(0L);
        when(employeeRepository.count()).thenReturn(0L);

        ClientDTO result = clientService.addClient(clientDTO);

        assertNull(result);
        verify(employeeRepository, times(1)).save(any(Employee.class));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void addClient_Success_AsNormalClient_ShouldSaveClientAndReturnDto() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(clientDTO.getPassword())).thenReturn("encodedPassword");
        when(modelMapper.map(clientDTO, Client.class)).thenReturn(client);

        when(clientRepository.count()).thenReturn(1L);
        when(employeeRepository.count()).thenReturn(0L);

        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.addClient(clientDTO);

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        verify(clientRepository, times(1)).save(client);
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void blockClientByEmail_Success() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));
        assertFalse(clientService.isClientBlocked(EMAIL));

        clientService.blockClientByEmail(EMAIL);

        assertTrue(clientService.isClientBlocked(EMAIL));
        verify(basketService, times(1)).clearBasket(EMAIL);
    }

    @Test
    void unblockClientByEmail_Success() {
        when(clientRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));

        clientService.blockClientByEmail(EMAIL);
        assertTrue(clientService.isClientBlocked(EMAIL));

        clientService.unblockClientByEmail(EMAIL);
        assertFalse(clientService.isClientBlocked(EMAIL));
    }
}
