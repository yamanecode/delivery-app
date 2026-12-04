package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.model.Client;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/*
With this annotation we define that this class handles
HTTP/HTTPS requests
*/
@RestController
public class ClientController {
    
    /* Simulate a database with a list of Clients
    built with Spring Boot REST delivery_api
    through our localhost:8080/client
    */
   @GetMapping("/client")
   public Client getClient() {
    return new Client("John", "Smith");
   }

    /* Simulating a database with a list of clients
        Returning a List
        https://localhost:8080/clients
    */
    @GetMapping("/clients")
    /* <List> is how we iterate over items in a list (Array) */
    public List<Client> getClients() {
        List<Client> clients = new ArrayList<>();
        clients.add(new Client("John", "Smith"));
        clients.add(new Client("Mary", "Jones"));
        clients.add(new Client("Peter", "Brown"));
        return clients;
    }

    /* remember: with special characters (like ã) the value in the URL must be encoded */
    // The value in the URL is injected directly into the method
    // http://localhost:8080/client/John/Smith
    @GetMapping("/client/{name}/{lastName}")
    public Client getClientByPathVariable(@PathVariable String name, @PathVariable String lastName) {
        return new Client(name, lastName);
    }

    // version where the values are passed as query params
    // URL: http://localhost:8080/client/query?name=John&lastName=Smith
    @GetMapping("/client/query")
    public Client getClientByQueryParam(
        @RequestParam String name, @RequestParam String lastName) {
        return new Client(name, lastName);
    }

}
