package com.deliverytech.delivery_api.service;

import com.deliverytech.delivery_api.dto.req.ClientReqDTO;
import com.deliverytech.delivery_api.dto.res.ClientResDTO;
import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.exception.EntityNotFoundException;
import com.deliverytech.delivery_api.repository.ClientRepository;
import com.deliverytech.delivery_api.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("Client Service Tests")
public class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;


    // Real ModelMapper; the tests validate the actual DTO <--> entity mapping
    @Spy
    private ModelMapper modelMapper= new ModelMapper();

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;

    @BeforeEach
    void setup() {
        client = new Client();
        client.setId(1L);
        client.setName("John Smith");
        client.setEmail("john@email.com");
        client.setPhone("11999999999");
        client.setAddress("100 A Street");
        client.setActive(true);  
    }

    private ClientReqDTO createDto() {
        ClientReqDTO dto = new ClientReqDTO();
        dto.setName("John Smith");
        dto.setEmail("john@email.com");
        dto.setPhone("11999999999");
        dto.setAddress("100 A Street");
        return dto;
    }

    @Test
    @DisplayName("Should save client with valid data")
    void should_SaveClient_When_ValidData() {
        // Given
        ClientReqDTO dto = createDto();
        when(clientRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> {
            Client c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });
    
        // When
        ClientResDTO result = clientService.registerClient(dto);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Smith", result.getName());
        assertEquals("john@email.com", result.getEmail());
        assertTrue(result.isActive());

        ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(captor.capture());
        assertTrue(captor.getValue().isActive());
        verify(clientRepository).findByEmail("john@email.com");
    }


    @Test
    @DisplayName("Should throw an exception when the email already exists")
    void should_ThrowException_When_EmailAlreadyExists() {
        // Given
        ClientReqDTO dto = createDto();
        when(clientRepository.findByEmail(anyString())).thenReturn(Optional.of(client));

        // When & Then
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> clientService.registerClient(dto)
        );

        assertEquals("Email already registered: john@email.com", exception.getMessage());
        verify(clientRepository, never()).save(any());
    }



    // ---------- lookups ----------

    @Test
    @DisplayName("Should find client by existing ID")
    void should_ReturnClient_When_IdExists() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        // When
        ClientResDTO result = clientService.findClientById(1L);

        // Then
        assertNotNull(result);
        assertEquals("John Smith", result.getName());
        verify(clientRepository).findById(1L);
    }

    @Test
    @DisplayName("Should throw an exception when the ID does not exist")
    void should_ThrowException_When_IdNotExists() {
        // Given
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> clientService.findClientById(999L));
        verify(clientRepository).findById(999L);
    }


    @Test
    @DisplayName("Should list only active clients")
    void should_ReturnActiveClients_When_Requested() {
        // Given
        when(clientRepository.findByActiveTrue()).thenReturn(List.of(client));

        // When
        List<ClientResDTO> result = clientService.listActiveClients();

        // Then
        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getName());
        verify(clientRepository).findByActiveTrue();
    }

    // ---------- updateClient ----------

    @Test
    @DisplayName("Should update existing client")
    void should_UpdateClient_When_ClientExists() {
        // Given
        ClientReqDTO dto = createDto();
        dto.setName("John Doe");
        dto.setEmail("john.doe@email.com");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.findByEmail("john.doe@email.com")).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        ClientResDTO result = clientService.updateClient(1L, dto);

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john.doe@email.com", result.getEmail());
        verify(clientRepository).save(any(Client.class));

    }

    @Test
    @DisplayName("Should not update when the new email belongs to another client")
    void should_ThrowException_When_UpdateEmailBelongsToAnotherClient() {
        // Given
        ClientReqDTO dto = createDto();
        dto.setEmail("other@email.com");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.findByEmail("other@email.com")).thenReturn(Optional.of(new Client()));

        // When & Then
        assertThrows(BusinessException.class,
            () -> clientService.updateClient(1L, dto));
        verify(clientRepository, never()).save(any());
    }


    @Test
    @DisplayName("Should throw an exception when updating a nonexistent client")
    void should_ThrowException_When_UpdatingNonExistentClient() {
        // Given
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> clientService.updateClient(999L, createDto()));
        verify(clientRepository, never()).save(any());
    }

    // ---------- toggleClientActive ----------

    @Test
    @DisplayName("Should deactivate active client")
    void should_DeactivateClient_When_ClientIsActive() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        ClientResDTO result = clientService.toggleClientActive(1L);

        // Then
        assertFalse(result.isActive());
        verify(clientRepository).save(client);
    }
}