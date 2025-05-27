package fr.mallyance.crm.application.facture;

import fr.mallyance.crm.domain.entities.Facture;
import fr.mallyance.crm.domain.facture.FactureServicePort;
import fr.mallyance.crm.infrastructure.repository.FactureRepository;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FactureService implements FactureServicePort {

    private final FactureRepository factureRepository;

    public FactureService(FactureRepository factureRepository) {
        this.factureRepository = factureRepository;
    }

    @Override
    public Facture getFacture(int id) {

        return null;
    }

    @Override
    public Facture getFacture(String reference) {

        return null;
    }

    @Override
    public List<Facture> getFactures() {
        return factureRepository.findAllFactures();
    }

    @Override
    public Facture ajouterFacture(Facture facture) {
        //Facture response = factureRepository.addFacture(facture);
        return factureRepository.addFacture(facture);
    }

    @Override
    public Facture modifierFacture(Facture facture) {
        if(factureRepository.findFacture(facture.getIdFacture()) != null){
            return factureRepository.updateFacture(facture);
        }
        return null;
    }


    // a modifier
    @Override
    public List<Facture> rechercherFactures(String reference, String nomFournisseur, Date dateEtablissement, Date dateEcheance) {
        // Logique simple : filtrer les factures existantes
        return factureRepository.findFacturesByParams(reference, nomFournisseur, dateEtablissement, dateEcheance);    }

    //if(factureRepository.findFactureByReference(facture.getReference()) != null){
    //    return factureRepository.updateFacture(facture);
    //}
    //    return null;

    @Override
    public List<Facture> getFacturesNonTraiteesEchues() {
        return factureRepository.findByStatutNotAndDateEcheanceBefore("payé", new Date());
    }


}
