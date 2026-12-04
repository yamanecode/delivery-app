package com.deliverytech.delivery_api.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import com.deliverytech.delivery_api.dto.req.ClientReqDTO;
import com.deliverytech.delivery_api.dto.res.ClientResDTO;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.exception.EntityNotFoundException;
import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.repository.ClientRepository;
import com.deliverytech.delivery_api.service.ClientService;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional 
public class ClientServiceImpl implements ClientService {
 
    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public ClientResDTO registerClient(ClientReqDTO dto) {
        // business rule: email must be unique
        if (clientRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BusinessException("Email already registered: " + dto.getEmail());
        }

        // converting the DTO into an Entity
        Client client = modelMapper.map(dto, Client.class);
        client.setActive(true);

        // Save the client in the database

        Client savedClient = clientRepository.save(client);

        // return our response DTO
        return modelMapper.map(savedClient, ClientResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResDTO findClientById(Long id) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Client not found with ID: " + id));

        return modelMapper.map(client, ClientResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResDTO findClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
            .orElseThrow(() -> new EntityNotFoundException("Client not found with email: " + email));

        return modelMapper.map(client, ClientResDTO.class);
    }

    @Override
    public ClientResDTO updateClient(Long id, ClientReqDTO dto) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Client not found with ID: " + id));

        // Validate unique email (if it changed)
        if (!client.getEmail().equals(dto.getEmail()) &&
            clientRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BusinessException("Email already registered: " + dto.getEmail());
        }

        // Update data
        client.setName(dto.getName());
        client.setEmail(dto.getEmail());
        client.setPhone(dto.getPhone());
        client.setAddress(dto.getAddress());

        Client updatedClient = clientRepository.save(client);
        return modelMapper.map(updatedClient, ClientResDTO.class);
    }

    @Override
    public ClientResDTO toggleClientActive(Long id) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Client not found with ID: " + id));

        client.setActive(!client.isActive());
        Client updatedClient = clientRepository.save(client);

        return modelMapper.map(updatedClient, ClientResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResDTO> listActiveClients() {
        List<Client> activeClients = clientRepository.findByActiveTrue();

        return activeClients.stream()
            .map(client -> modelMapper.map(client, ClientResDTO.class))
            .collect(Collectors.toList());
    }
}
