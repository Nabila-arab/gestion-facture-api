package fr.mallyance.crm.exposition.facture.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.mallyance.crm.domain.entities.Facture;
import fr.mallyance.crm.domain.facture.FactureServicePort;
import fr.mallyance.crm.exposition.facture.dto.FactureDto;
import fr.mallyance.crm.exposition.facture.mapper.FactureMapper;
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

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FactureController.class)
@AutoConfigureMockMvc(addFilters = false)
class FactureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FactureServicePort factureService;

    @SpyBean
    private FactureMapper factureMapper;

    private FactureDto buildFactureDto() {
        FactureDto dto = new FactureDto();
        dto.setIdFacture(1);
        dto.setReference("REF-001");
        dto.setMontantHT(new BigDecimal("100.00"));
        dto.setMontantTTC(new BigDecimal("120.00"));
        dto.setNomClient("Client A");
        dto.setNomFournisseur("Fournisseur A");
        dto.setStatut("non payé");
        return dto;
    }

    private Facture buildFacture() {
        Facture f = new Facture();
        f.setIdFacture(1);
        f.setReference("REF-001");
        f.setMontantHT(new BigDecimal("100.00"));
        f.setMontantTTC(new BigDecimal("120.00"));
        f.setNomClient("Client A");
        f.setNomFournisseur("Fournisseur A");
        f.setStatut("non payé");
        f.setDateEtablissement(new Date());
        f.setDateEcheance(new Date());
        return f;
    }

    @Test
    @DisplayName("POST /api/factures - créer une facture")
    void addFacture_returns200() throws Exception {
        FactureDto dto = buildFactureDto();
        // Le contrôleur n'utilise pas la valeur de retour du service, mais on la mock quand même
        Mockito.when(factureService.ajouterFacture(Mockito.any(Facture.class)))
                .thenReturn(buildFacture());

        mockMvc.perform(post("/api/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.reference", is("REF-001")))
                .andExpect(jsonPath("$.nomClient", is("Client A")))
                .andExpect(jsonPath("$.nomFournisseur", is("Fournisseur A")));
    }

    @Test
    @DisplayName("GET /api/factures - liste des factures")
    void getFactures_returnsList() throws Exception {
        Mockito.when(factureService.getFactures())
                .thenReturn(Arrays.asList(buildFacture(), buildFacture()));

        mockMvc.perform(get("/api/factures"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].reference", is("REF-001")));
    }

    @Test
    @DisplayName("GET /api/factures/search - 400 si aucun filtre")
    void searchFactures_returns400WhenNoFilters() throws Exception {
        mockMvc.perform(get("/api/factures/search"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/factures/search - 404 si aucun résultat")
    void searchFactures_returns404WhenNoResult() throws Exception {
        Mockito.when(factureService.rechercherFactures(Mockito.eq("REF-001"), Mockito.isNull(), Mockito.isNull(), Mockito.isNull()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/factures/search").param("reference", "REF-001"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/factures/search - 200 avec résultats")
    void searchFactures_returns200WithResults() throws Exception {
        Mockito.when(factureService.rechercherFactures(Mockito.eq("REF-001"), Mockito.isNull(), Mockito.isNull(), Mockito.isNull()))
                .thenReturn(Collections.singletonList(buildFacture()));

        mockMvc.perform(get("/api/factures/search").param("reference", "REF-001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].reference", is("REF-001")));
    }

    @Test
    @DisplayName("PUT /api/factures/{reference} - mise à jour OK")
    void updateFacture_returns200() throws Exception {
        Facture updated = buildFacture();
        updated.setStatut("payé");
        Mockito.when(factureService.modifierFacture(Mockito.any(Facture.class)))
                .thenReturn(updated);

        FactureDto body = buildFactureDto();
        body.setStatut("payé");

        mockMvc.perform(put("/api/factures/{reference}", "REF-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut", is("payé")))
                .andExpect(jsonPath("$.reference", is("REF-001")));
    }
}

