package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {

    Page<ClientDTO> getAllClients(Pageable pageable);

    ClientDTO getClientByEmail(String email);

    void checkClientPresence(String email);

    ClientDTO updateClientByEmail(String email, ClientDTO client);

    void deleteClientByEmail(String email);

    ClientDTO addClient(ClientDTO client);

    void blockClientByEmail(String email);

    void unblockClientByEmail(String email);

    boolean isClientBlocked(String email);
}
