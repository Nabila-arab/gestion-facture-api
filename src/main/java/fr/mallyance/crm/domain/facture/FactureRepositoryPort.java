package fr.mallyance.crm.domain.facture;

import fr.mallyance.crm.domain.entities.Facture;
import fr.mallyance.crm.infrastructure.entities.FactureEntity;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface FactureRepositoryPort {

    public Facture findFacture(int id);
    public Facture findFactureByReference(String reference);
    public Facture addFacture(Facture facture);
    public List<Facture> findAllFactures();
    public List<Facture> findByDateEcheance(LocalDate date);

    List<Facture> getFacturesNonTraiteesEchues();
    List<Facture> findByStatutNotAndDateEcheanceBefore(String statut, Date date);

    public List<Facture> findFacturesByParams(String reference, String nomFournisseur, Date dateEtablissement, Date dateEcheance);
    public Facture updateFacture(Facture facture);

}
