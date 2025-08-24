package fr.mallyance.crm.exposition.client.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.mallyance.crm.domain.entities.Client;
import fr.mallyance.crm.exposition.client.dto.ClientDto;
import fr.mallyance.crm.exposition.client.mapper.ClientMapper;
import fr.mallyance.crm.application.client.ClientService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ClientController.class)
@AutoConfigureMockMvc(addFilters = false)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientService clientService;

    @SpyBean
    private ClientMapper clientMapper;

    private ClientDto buildClientDto() {
        ClientDto dto = new ClientDto();
        dto.setId(1);
        dto.setRaisonSociale("ACME");
        dto.setTelephone("0102030405");
        dto.setEmail("contact@acme.fr");
        dto.setAdresse("1 rue X");
        return dto;
    }

    private Client buildClient() {
        Client c = new Client();
        c.setIdClient(1);
        c.setRaisonSociale("ACME");
        c.setTelephone("0102030405");
        c.setEmail("contact@acme.fr");
        c.setAdresse("1 rue X");
        return c;
    }

    @Test
    @DisplayName("POST /api/clients - créer un client")
    void addClient_returns200() throws Exception {
        Mockito.when(clientService.ajouterClient(Mockito.any(Client.class)))
                .thenReturn(buildClient());

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildClientDto())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.raisonSociale", is("ACME")))
                .andExpect(jsonPath("$.email", is("contact@acme.fr")));
    }

    @Test
    @DisplayName("GET /api/clients - liste des clients")
    void getClients_returnsList() throws Exception {
        List<Client> clients = Arrays.asList(buildClient(), buildClient());
        Mockito.when(clientService.getClients()).thenReturn(clients);

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].raisonSociale", is("ACME")));
    }

    @Test
    @DisplayName("PUT /api/clients/{raisonSociale} - mise à jour OK")
    void updateClient_returns200() throws Exception {
        Client updated = buildClient();
        updated.setTelephone("0505050505");
        Mockito.when(clientService.modifierClient(Mockito.any(Client.class)))
                .thenReturn(updated);

        ClientDto body = buildClientDto();
        body.setTelephone("0505050505");

        mockMvc.perform(put("/api/clients/{raisonSociale}", "ACME")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telephone", is("0505050505")))
                .andExpect(jsonPath("$.raisonSociale", is("ACME")));
    }
}

