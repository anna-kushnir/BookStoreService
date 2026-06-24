package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final BasketService basketService;
    private final PasswordEncoder passwordEncoder;

    private final Set<String> blockedEmails = ConcurrentHashMap.newKeySet();

    @Override
    public Page<ClientDTO> getAllClients(Pageable pageable) {
        return clientRepository.findAll(pageable)
                .map(c -> modelMapper.map(c, ClientDTO.class));
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        return modelMapper.map(clientRepository.findByEmail(email)
                        .orElseThrow(() -> new NotFoundException("Client with email '" + email + "' not found")),
                ClientDTO.class);
    }

    @Override
    public void checkClientPresence(String email) {
        clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email '" + email + "' not found"));
    }

    @Override
    public ClientDTO updateClientByEmail(String email, ClientDTO client) {
        Client existingClient = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email '" + email + "' not found"));

        existingClient.setName(client.getName());
        existingClient.setBalance(client.getBalance());
        return modelMapper.map(clientRepository.save(existingClient), ClientDTO.class);
    }

    @Override
    public void deleteClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email '" + email + "' not found"));

        clientRepository.delete(client);
    }

    private Employee toEmployee(Client client) {
        Employee employee = new Employee();
        employee.setEmail(client.getEmail());
        employee.setName(client.getName());
        employee.setPassword(client.getPassword());
        return employee;
    }

    @Override
    public ClientDTO addClient(ClientDTO clientDTO) {
        if (clientRepository.findByEmail(clientDTO.getEmail()).isPresent()
                || employeeRepository.findByEmail(clientDTO.getEmail()).isPresent()) {
            throw new AlreadyExistException("User with email '" + clientDTO.getEmail() + "' already exists");
        }

        String encodedPassword = passwordEncoder.encode(clientDTO.getPassword());
        long totalUsers = clientRepository.count() + employeeRepository.count();
        Client client = modelMapper.map(clientDTO, Client.class);
        client.setPassword(encodedPassword);

        if (totalUsers == 0) {
            employeeRepository.save(toEmployee(client));
            return null;
        }
        return modelMapper.map(clientRepository.save(client), ClientDTO.class);
    }

    @Override
    public void blockClientByEmail(String email) {
        checkClientPresence(email);
        blockedEmails.add(email);
        basketService.clearBasket(email);
    }

    @Override
    public void unblockClientByEmail(String email) {
        checkClientPresence(email);
        blockedEmails.remove(email);
    }

    @Override
    public boolean isClientBlocked(String email) {
        return blockedEmails.contains(email);
    }
}
