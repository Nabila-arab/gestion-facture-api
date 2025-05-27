package fr.mallyance.crm.domain.facture;


import fr.mallyance.crm.domain.entities.Facture;

import java.util.Date;
import java.util.List;

public interface FactureServicePort {
    public Facture getFacture(int id);
    public Facture getFacture(String reference);
    public List<Facture> getFactures();
    public Facture ajouterFacture(Facture facture );
    public Facture modifierFacture(Facture facture);

    List<Facture> rechercherFactures(String reference, String nomFournisseur, Date dateEtablissement, Date dateEcheance);
    List<Facture> getFacturesNonTraiteesEchues();

}
