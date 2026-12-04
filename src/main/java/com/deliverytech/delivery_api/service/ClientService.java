package com.deliverytech.delivery_api.service;

import com.deliverytech.delivery_api.dto.req.ClientReqDTO;
import com.deliverytech.delivery_api.dto.res.ClientResDTO;
import com.deliverytech.delivery_api.model.Client;

import java.util.List;

public interface ClientService {

    ClientResDTO registerClient(ClientReqDTO dto);

    ClientResDTO findClientById(Long id);

    ClientResDTO findClientByEmail(String email);

    ClientResDTO updateClient(Long id, ClientReqDTO dto);

    ClientResDTO toggleClientActive(Long id);

    List<ClientResDTO> listActiveClients();

}
