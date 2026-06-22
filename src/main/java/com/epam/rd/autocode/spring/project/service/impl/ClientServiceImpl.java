package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.BasketService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final BasketService basketService;

    private final Set<String> blockedEmails = ConcurrentHashMap.newKeySet();

    @Override
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(c -> modelMapper.map(c, ClientDTO.class))
                .toList();
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        return modelMapper.map(clientRepository.findByEmail(email)
                        .orElseThrow(() -> new NotFoundException("Client with email '" + email + "' not found")),
                ClientDTO.class);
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

    @Override
    public ClientDTO addClient(ClientDTO client) {
        if (clientRepository.findByEmail(client.getEmail()).isPresent()
                || employeeRepository.findByEmail(client.getEmail()).isPresent()) {
            throw new AlreadyExistException("User with email '" + client.getEmail() + "' already exists");
        }
        return modelMapper.map(clientRepository.save(modelMapper.map(client, Client.class)), ClientDTO.class);
    }

    @Override
    public void blockClientByEmail(String email) {
        clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email '" + email + "' not found"));
        blockedEmails.add(email);
        basketService.clearBasket(email);
    }

    @Override
    public void unblockClientByEmail(String email) {
        blockedEmails.remove(email);
    }

    @Override
    public boolean isClientBlocked(String email) {
        return blockedEmails.contains(email);
    }
}
