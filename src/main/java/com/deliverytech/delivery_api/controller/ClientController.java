package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.model.Client;

import com.deliverytech.delivery_api.dto.req.ClientReqDTO;
import com.deliverytech.delivery_api.dto.res.ClientResDTO;
import com.deliverytech.delivery_api.service.ClientService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;

/*
With this annotation we define that this class handles
HTTP/HTTPS requests
*/
@RestController
@RequestMapping("/clients")
/*
Allows access from any origin,
since it uses the "*" expression
*/
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Client-related operations")
public class ClientController {

    // injecting the client service
    private final ClientService clientService;


    /*
    Using the POST verb to register a client
    */
    @PostMapping 

    /*
    The @Valid annotation validates the client object received in the request body
    through the @RequestBody annotation, which indicates the client object is sent in the request body
    */
   @Operation(summary = "Register client",
                description = "Registers a new client in the system"
   )
   @ApiResponses({
       @ApiResponse(responseCode = "201", description = "Client registered successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid data")
   })
    public ResponseEntity<ClientResDTO>
    registerClient(@Valid 
        @RequestBody ClientReqDTO dto) {
            ClientResDTO client = clientService.registerClient(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(client);
    }

    /*
    List all active clients
    */
    @GetMapping
    public ResponseEntity<List<ClientResDTO>> list() {
        List<ClientResDTO> clients = clientService.listActiveClients();
        return ResponseEntity.ok(clients);
    }

    /*
    Find client by ID
    */
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id,
        @Valid @RequestBody ClientReqDTO dto
    ) {
        ClientResDTO client = clientService.updateClient(id, dto);

        if (client != null) {
            return ResponseEntity.ok(client);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /*
    Update client
    */
    @PutMapping("/{id}")
    public ResponseEntity<ClientResDTO> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientReqDTO dto) {
        ClientResDTO client = clientService.updateClient(id, dto);
        return ResponseEntity.ok(client);
    }

    /*
    activate and deactivate client (soft delete)
    */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ClientResDTO> toggleClientActive(
            @PathVariable Long id) {
        ClientResDTO client = clientService.toggleClientActive(id);
        return ResponseEntity.ok(client);
    }

    /*
    Find client by email
    */
    @GetMapping("/email/{email}")
    public ResponseEntity<ClientResDTO> findByEmail(@PathVariable String email) {
        ClientResDTO client = clientService.findClientByEmail(email);
        return ResponseEntity.ok(client);
    }
}
