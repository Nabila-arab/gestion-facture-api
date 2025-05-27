package fr.mallyance.crm.infrastructure.jpa;

import fr.mallyance.crm.infrastructure.entities.FactureEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FactureRepositoryJpa extends JpaRepository<FactureEntity, Integer> {

    Optional<List<FactureEntity>> findAllByNomClient(String nomClient);

    @Query("SELECT f FROM FactureEntity f WHERE f.dateEcheance <= :targetDate")
    List<FactureEntity> findByDateEcheance(@Param("targetDate") LocalDate targetDate);



    @Query("""
    SELECT f FROM FactureEntity f
    WHERE (:reference IS NULL OR f.reference = :reference)
      AND (:nomFournisseur IS NULL OR f.nomFournisseur = :nomFournisseur)
      AND (:dateEtablissement IS NULL OR f.dateEtablissement = :dateEtablissement)
      AND (:dateEcheance IS NULL OR f.dateEcheance = :dateEcheance)
""")
    List<FactureEntity> findByParams(
            @Param("reference") String reference,
            @Param("nomFournisseur") String nomFournisseur,
            @Param("dateEtablissement") Date dateEtablissement,
            @Param("dateEcheance") Date dateEcheance
    );


    List<FactureEntity> findByStatutNotAndDateEcheanceBefore(String statut, java.util.Date date);
}
