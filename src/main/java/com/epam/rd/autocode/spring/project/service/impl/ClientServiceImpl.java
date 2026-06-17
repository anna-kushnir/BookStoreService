package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;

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

        existingClient.setPassword(client.getPassword());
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
        return modelMapper.map(clientRepository.save(modelMapper.map(client, Client.class)), ClientDTO.class);
    }
}
