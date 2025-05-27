package fr.mallyance.crm.infrastructure.repository;

import fr.mallyance.crm.domain.entities.Facture;
import fr.mallyance.crm.domain.facture.FactureRepositoryPort;
import fr.mallyance.crm.infrastructure.entities.FactureEntity;
import fr.mallyance.crm.infrastructure.jpa.FactureRepositoryJpa;
import fr.mallyance.crm.infrastructure.mappers.FactureMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository

public class FactureRepository implements FactureRepositoryPort {


    private final FactureRepositoryJpa factureRepositoryJpa;

    private final FactureMapper factureMapper;

    @PersistenceContext
    private EntityManager entityManager;

    public FactureRepository(FactureRepositoryJpa factureRepositoryJpa, FactureMapper factureMapper) {
        this.factureRepositoryJpa = factureRepositoryJpa;
        this.factureMapper = factureMapper;
    }

    @Override
    public Facture findFacture(int id) {
        Optional<FactureEntity> factureMybe = factureRepositoryJpa.findById(id);

        return factureMybe.map(factureMapper::mapToFacture).orElse(null);
    }

    @Override
    public Facture findFactureByReference(String reference) {

        //Optional<FactureEntity> factureMybe = factureRepositoryJpa.findById(reference);
//
        //return factureMybe.map(factureMapper::mapToFacture).orElse(null);
        return null;
    }

    @Override
    public Facture addFacture(Facture facture) {
        FactureEntity factureEntity = factureMapper.mapToFactureEntity(facture);
        FactureEntity entity = factureRepositoryJpa.save(factureEntity);
        return factureMapper.mapToFacture(entity);
    }

    @Override
    public List<Facture> findAllFactures() {
        Optional<List<FactureEntity>> factureEntitiesMybe = Optional.of(factureRepositoryJpa.findAll()); //llByNomClient("");
        if(factureEntitiesMybe.isPresent()) {
            List<Facture> factures = new ArrayList<>();
            factureEntitiesMybe.get().forEach(entity -> {
                factures.add(factureMapper.mapToFacture(entity));
            });
            return factures;
        }else{
            // gestion d'exception
            return new ArrayList<>();
        }
    }

    @Override
    public List<Facture> findByDateEcheance(LocalDate date) {
        List<Facture> factures = new ArrayList<>();

        factureRepositoryJpa.findByDateEcheance(date).forEach(entity -> {
            factures.add(factureMapper.mapToFacture(entity));
        });

        return factures;
    }

    @Override
    public Facture updateFacture(Facture facture) {
        return factureMapper.mapToFacture(factureRepositoryJpa.save(factureMapper.mapToFactureEntity(facture)));
    }




    @Override
    public List<Facture> findFacturesByParams(String reference, String nomFournisseur, Date dateEtablissement, Date dateEcheance) {
        // Convertir java.util.Date en java.sql.Date pour comparaison
        java.sql.Date sqlDateEtablissement = (dateEtablissement == null) ? null : new java.sql.Date(dateEtablissement.getTime());
        java.sql.Date sqlDateEcheance = (dateEcheance == null) ? null : new java.sql.Date(dateEcheance.getTime());


        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<FactureEntity> query = cb.createQuery(FactureEntity.class);
        Root<FactureEntity> facture = query.from(FactureEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        if (reference != null && !reference.isEmpty()) {
            predicates.add(cb.equal(facture.get("reference"), reference));
        }
        if (nomFournisseur != null && !nomFournisseur.isEmpty()) {
            predicates.add(cb.equal(facture.get("nomFournisseur"), nomFournisseur));
        }
        if (dateEtablissement != null) {
            predicates.add(cb.equal(facture.get("dateEtablissement"), dateEtablissement));
        }
        if (dateEcheance != null) {
            predicates.add(cb.equal(facture.get("dateEcheance"), dateEcheance));
        }

        query.select(facture)
                .where(cb.and(predicates.toArray(new Predicate[0])));

        List<FactureEntity> resultList = entityManager.createQuery(query).getResultList();

        // Mappe les entités vers les objets domaine Facture
        return resultList.stream()
                .map(factureMapper::mapToFacture)
                .collect(Collectors.toList());


    /*List<FactureEntity> allEntities = factureRepositoryJpa.findByParams(reference, nomFournisseur, sqlDateEtablissement, sqlDateEcheance);

        return allEntities.stream()
                .filter(entity -> reference == null || reference.isEmpty() || entity.getReference().equalsIgnoreCase(reference))
                .filter(entity -> nomFournisseur == null || nomFournisseur.isEmpty() || entity.getNomFournisseur().equalsIgnoreCase(nomFournisseur))
                .filter(entity -> dateEtablissement == null || entity.getDateEtablissement().equals(dateEtablissement))
                .filter(entity -> dateEcheance == null || entity.getDateEcheance().equals(dateEcheance))
                .map(factureMapper::mapToFacture)
                .collect(Collectors.toList());
    */
    }



    @Override
    public List<Facture> getFacturesNonTraiteesEchues() {
        LocalDate aujourdHui = LocalDate.now();

        List<FactureEntity> entities = factureRepositoryJpa.findAll();

        List<Facture> facturesEnRetard = entities.stream()
                .filter(f -> f.getDateEcheance() != null
                        && f.getDateEcheance().toLocalDate().isBefore(aujourdHui)
                        && !"payé".equalsIgnoreCase(f.getStatut()))
                .map(factureMapper::mapToFacture)
                .collect(Collectors.toList());

        return facturesEnRetard;
    }

    @Override
    public List<Facture> findByStatutNotAndDateEcheanceBefore(String statut, Date date) {
        List<FactureEntity> entities = factureRepositoryJpa.findByStatutNotAndDateEcheanceBefore(statut, date);

        return entities.stream()
                .map(factureMapper::mapToFacture)
                .collect(Collectors.toList());
    }



}

