package fr.mallyance.crm.infrastructure.repository;

import fr.mallyance.crm.domain.entities.Client;
import fr.mallyance.crm.infrastructure.entities.ClientEntity;
import fr.mallyance.crm.infrastructure.jpa.ClientRepositoryJpa;
import fr.mallyance.crm.infrastructure.mappers.ClientMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ClientRepositoryTest {

    @Mock
    private ClientRepositoryJpa clientRepositoryJpa;

    @Mock
    private ClientMapper clientMapper;

    private ClientRepository repository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        repository = new ClientRepository(clientRepositoryJpa, clientMapper);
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

    private ClientEntity buildEntity() {
        ClientEntity e = new ClientEntity();
        e.setIdClient(1);
        e.setRaisonSociale("ACME");
        e.setTelephone("0102030405");
        e.setEmail("contact@acme.fr");
        e.setAdresse("1 rue X");
        return e;
    }

    @Test
    @DisplayName("addClient mappe et persiste via JPA, puis remappe en domaine")
    void addClient_ok() {
        Client toAdd = buildClient();
        ClientEntity entity = buildEntity();
        when(clientMapper.mapToClientEntity(toAdd)).thenReturn(entity);
        when(clientRepositoryJpa.save(entity)).thenReturn(entity);
        when(clientMapper.mapToClient(entity)).thenReturn(buildClient());

        Client saved = repository.addClient(toAdd);

        assertThat(saved.getRaisonSociale()).isEqualTo("ACME");
        verify(clientMapper).mapToClientEntity(toAdd);
        verify(clientRepositoryJpa).save(entity);
        verify(clientMapper).mapToClient(entity);
    }

    @Test
    @DisplayName("findAllClients retourne la liste mappée")
    void findAllClients_ok() {
        ClientEntity e1 = buildEntity();
        ClientEntity e2 = buildEntity();
        when(clientRepositoryJpa.findAll()).thenReturn(Arrays.asList(e1, e2));
        when(clientMapper.mapToClient(e1)).thenReturn(buildClient());
        when(clientMapper.mapToClient(e2)).thenReturn(buildClient());

        List<Client> result = repository.findAllClients();

        assertThat(result).hasSize(2);
        verify(clientRepositoryJpa).findAll();
        verify(clientMapper, times(2)).mapToClient(any(ClientEntity.class));
    }

    @Test
    @DisplayName("updateClient sauvegarde et remappe")
    void updateClient_ok() {
        Client domain = buildClient();
        ClientEntity entity = buildEntity();

        when(clientMapper.mapToClientEntity(domain)).thenReturn(entity);
        when(clientRepositoryJpa.save(entity)).thenReturn(entity);
        when(clientMapper.mapToClient(entity)).thenReturn(domain);

        Client updated = repository.updateClient(domain);

        assertThat(updated).isNotNull();
        verify(clientMapper).mapToClientEntity(domain);
        verify(clientRepositoryJpa).save(entity);
        verify(clientMapper).mapToClient(entity);
    }

    @Test
    @DisplayName("findClient et findClientByReference non implémentés retournent null")
    void notImplementedMethods_returnNull() {
        assertThat(repository.findClient(1)).isNull();
        assertThat(repository.findClientByReference("ACME")).isNull();
    }
}

