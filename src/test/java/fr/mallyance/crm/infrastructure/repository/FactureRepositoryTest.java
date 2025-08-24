package fr.mallyance.crm.infrastructure.repository;

import fr.mallyance.crm.domain.entities.Facture;
import fr.mallyance.crm.infrastructure.entities.FactureEntity;
import fr.mallyance.crm.infrastructure.jpa.FactureRepositoryJpa;
import fr.mallyance.crm.infrastructure.mappers.FactureMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FactureRepositoryTest {

    @Mock
    private FactureRepositoryJpa factureRepositoryJpa;

    @Mock
    private FactureMapper factureMapper;

    @Mock
    private EntityManager entityManager;

    @Mock
    private CriteriaBuilder cb;

    @Mock
    private CriteriaQuery<FactureEntity> cq;

    @Mock
    private Root<FactureEntity> root;

    @Mock
    private Predicate predicate;

    @Mock
    private TypedQuery<FactureEntity> typedQuery;

    private FactureRepository repository;

    @BeforeEach
    void setup() throws Exception {
        MockitoAnnotations.openMocks(this);
        repository = new FactureRepository(factureRepositoryJpa, factureMapper);
        // inject EntityManager via reflection
        var field = FactureRepository.class.getDeclaredField("entityManager");
        field.setAccessible(true);
        field.set(repository, entityManager);
    }

    private FactureEntity buildEntity(int id, String ref) {
        FactureEntity e = new FactureEntity();
        e.setIdFacture(id);
        e.setReference(ref);
        e.setDateEtablissement(Date.valueOf(LocalDate.now().minusDays(10)));
        e.setDateEcheance(Date.valueOf(LocalDate.now().plusDays(10)));
        e.setTjm(new BigDecimal("650"));
        e.setNbJours(10);
        e.setMontantHT(1000);
        e.setMontantTTC(1200);
        e.setNomClient("Client A");
        e.setNomFournisseur("Fournisseur A");
        e.setStatut("non payé");
        return e;
    }

    private Facture buildDomain(int id, String ref) {
        Facture f = new Facture();
        f.setIdFacture(id);
        f.setReference(ref);
        f.setMontantHT(new BigDecimal("1000"));
        f.setMontantTTC(new BigDecimal("1200"));
        f.setNomClient("Client A");
        f.setNomFournisseur("Fournisseur A");
        f.setStatut("non payé");
        f.setDateEtablissement(new java.util.Date());
        f.setDateEcheance(new java.util.Date());
        return f;
    }

    @Test
    @DisplayName("findFacture mappe l'Optional vers domaine")
    void findFacture_ok() {
        FactureEntity entity = buildEntity(1, "REF-001");
        when(factureRepositoryJpa.findById(1)).thenReturn(Optional.of(entity));
        when(factureMapper.mapToFacture(entity)).thenReturn(buildDomain(1, "REF-001"));

        Facture result = repository.findFacture(1);
        assertThat(result).isNotNull();
        assertThat(result.getReference()).isEqualTo("REF-001");
    }

    @Test
    @DisplayName("findFactureByReference non implémenté retourne null")
    void findFactureByReference_notImplemented() {
        assertThat(repository.findFactureByReference("REF-001")).isNull();
    }

    @Test
    @DisplayName("addFacture mappe -> save -> remappe")
    void addFacture_ok() {
        Facture domain = buildDomain(0, "REF-NEW");
        FactureEntity entity = buildEntity(99, "REF-NEW");
        when(factureMapper.mapToFactureEntity(domain)).thenReturn(entity);
        when(factureRepositoryJpa.save(entity)).thenReturn(entity);
        when(factureMapper.mapToFacture(entity)).thenReturn(buildDomain(99, "REF-NEW"));

        Facture saved = repository.addFacture(domain);
        assertThat(saved.getIdFacture()).isEqualTo(99);
        assertThat(saved.getReference()).isEqualTo("REF-NEW");
        verify(factureMapper).mapToFactureEntity(domain);
        verify(factureRepositoryJpa).save(entity);
        verify(factureMapper).mapToFacture(entity);
    }

    @Test
    @DisplayName("findAllFactures retourne liste mappée")
    void findAllFactures_ok() {
        FactureEntity e1 = buildEntity(1, "REF-001");
        FactureEntity e2 = buildEntity(2, "REF-002");
        when(factureRepositoryJpa.findAll()).thenReturn(Arrays.asList(e1, e2));
        when(factureMapper.mapToFacture(e1)).thenReturn(buildDomain(1, "REF-001"));
        when(factureMapper.mapToFacture(e2)).thenReturn(buildDomain(2, "REF-002"));

        List<Facture> res = repository.findAllFactures();
        assertThat(res).hasSize(2);
        assertThat(res.get(0).getReference()).isEqualTo("REF-001");
    }

    @Test
    @DisplayName("findByDateEcheance délègue au JPA et mappe")
    void findByDateEcheance_ok() {
        LocalDate target = LocalDate.now();
        FactureEntity e = buildEntity(3, "REF-003");
        when(factureRepositoryJpa.findByDateEcheance(target)).thenReturn(Collections.singletonList(e));
        when(factureMapper.mapToFacture(e)).thenReturn(buildDomain(3, "REF-003"));

        List<Facture> res = repository.findByDateEcheance(target);
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getReference()).isEqualTo("REF-003");
    }

    @Test
    @DisplayName("updateFacture mappe -> save -> remappe")
    void updateFacture_ok() {
        Facture domain = buildDomain(1, "REF-001");
        FactureEntity entity = buildEntity(1, "REF-001");
        when(factureMapper.mapToFactureEntity(domain)).thenReturn(entity);
        when(factureRepositoryJpa.save(entity)).thenReturn(entity);
        when(factureMapper.mapToFacture(entity)).thenReturn(domain);

        Facture updated = repository.updateFacture(domain);
        assertThat(updated).isNotNull();
        verify(factureMapper).mapToFactureEntity(domain);
        verify(factureRepositoryJpa).save(entity);
        verify(factureMapper).mapToFacture(entity);
    }

    @Test
    @DisplayName("findFacturesByParams via Criteria API retourne liste mappée")
    void findFacturesByParams_ok() {
        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(FactureEntity.class)).thenReturn(cq);
        when(cq.from(FactureEntity.class)).thenReturn(root);
        when(cb.and(any(Predicate[].class))).thenReturn(predicate);
        when(cq.select(root)).thenReturn(cq);
        when(cq.where(any(Predicate.class))).thenReturn(cq);
        when(entityManager.createQuery(cq)).thenReturn(typedQuery);

        FactureEntity e = buildEntity(10, "REF-X");
        when(typedQuery.getResultList()).thenReturn(Collections.singletonList(e));
        when(factureMapper.mapToFacture(e)).thenReturn(buildDomain(10, "REF-X"));

        List<Facture> res = repository.findFacturesByParams("REF-X", null, null, null);

        assertThat(res).hasSize(1);
        assertThat(res.get(0).getReference()).isEqualTo("REF-X");
    }

    @Test
    @DisplayName("getFacturesNonTraiteesEchues filtre correct et mappe")
    void getFacturesNonTraiteesEchues_ok() {
        FactureEntity overdueUnpaid = buildEntity(11, "REF-A");
        overdueUnpaid.setDateEcheance(Date.valueOf(LocalDate.now().minusDays(2)));
        overdueUnpaid.setStatut("non payé");

        FactureEntity overduePaid = buildEntity(12, "REF-B");
        overduePaid.setDateEcheance(Date.valueOf(LocalDate.now().minusDays(3)));
        overduePaid.setStatut("payé");

        FactureEntity futureUnpaid = buildEntity(13, "REF-C");
        futureUnpaid.setDateEcheance(Date.valueOf(LocalDate.now().plusDays(5)));
        futureUnpaid.setStatut("non payé");

        when(factureRepositoryJpa.findAll()).thenReturn(Arrays.asList(overdueUnpaid, overduePaid, futureUnpaid));
        when(factureMapper.mapToFacture(overdueUnpaid)).thenReturn(buildDomain(11, "REF-A"));

        List<Facture> res = repository.getFacturesNonTraiteesEchues();
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getReference()).isEqualTo("REF-A");
    }

    @Test
    @DisplayName("findByStatutNotAndDateEcheanceBefore délègue et mappe")
    void findByStatutNotAndDateEcheanceBefore_ok() {
        java.util.Date cutoff = new java.util.Date();
        FactureEntity e = buildEntity(14, "REF-14");
        when(factureRepositoryJpa.findByStatutNotAndDateEcheanceBefore("payé", cutoff))
                .thenReturn(Collections.singletonList(e));
        when(factureMapper.mapToFacture(e)).thenReturn(buildDomain(14, "REF-14"));

        List<Facture> res = repository.findByStatutNotAndDateEcheanceBefore("payé", cutoff);
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getReference()).isEqualTo("REF-14");
    }
}

