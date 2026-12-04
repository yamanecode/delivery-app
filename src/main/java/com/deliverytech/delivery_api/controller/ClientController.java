package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.model.Client;

import com.deliverytech.delivery_api.dto.req.ClientReqDTO;
import com.deliverytech.delivery_api.dto.res.ClientResDTO;
import com.deliverytech.delivery_api.service.ClientService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    /*
    Class logger. Logs automatically receive the correlationId
    (via CorrelationIdFilter) and the traceId (via Micrometer Tracing) through the MDC.
    */
    private static final Logger logger = LoggerFactory.getLogger(ClientController.class);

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
            logger.info("Client registration started");

            ClientResDTO client = clientService.registerClient(dto);

            logger.info("Client registered with ID {}", client.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(client);
    }

    /*
    List all active clients
    */
    @GetMapping
    public ResponseEntity<List<ClientResDTO>> list() {
        logger.debug("Listing of active clients requested");

        List<ClientResDTO> clients = clientService.listActiveClients();

        logger.debug("Listing returned {} clients", clients.size());
        return ResponseEntity.ok(clients);
    }

    /*
    Find client by ID
    */
    @GetMapping("/{id}")
    public ResponseEntity<ClientResDTO> findById(@PathVariable Long id) {
        logger.debug("Lookup of client by ID {}", id);
        return ResponseEntity.ok(clientService.findClientById(id));
    }

    /*
    Update client
    */
    @PutMapping("/{id}")
    public ResponseEntity<ClientResDTO> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientReqDTO dto) {
        logger.info("Update of client ID {} started", id);

        ClientResDTO client = clientService.updateClient(id, dto);

        logger.info("Client ID {} updated", id);
        return ResponseEntity.ok(client);
    }

    /*
    activate and deactivate client (soft delete)
    */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ClientResDTO> toggleClientActive(
            @PathVariable Long id) {
        logger.info("Status change of client ID {} requested", id);

        ClientResDTO client = clientService.toggleClientActive(id);

        logger.info("Status of client ID {} updated", id);
        return ResponseEntity.ok(client);
    }

    /*
    Find client by email
    */
    @GetMapping("/email/{email}")
    public ResponseEntity<ClientResDTO> findByEmail(@PathVariable String email) {
        logger.debug("Lookup of client by email {}", maskEmail(email));

        ClientResDTO client = clientService.findClientByEmail(email);
        return ResponseEntity.ok(client);
    }

    /*
    Masks the email before writing it to the log (e.g. jo***@domain.com),
    because email is personal data (LGPD) and the logs are saved to a file
    */
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        String prefix = email.substring(0, Math.min(2, atIndex));
        return prefix + "***" + email.substring(atIndex);
    }

}