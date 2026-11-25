package agro.ga.Duskwood.service;

import agro.ga.Duskwood.dto.DistributionForm;
import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

/** F4 : catalogue des intrants et distribution à crédit. */
@Service
@RequiredArgsConstructor
public class IntrantService {
    private final IntrantRepository intrantRepo;
    private final DistributionIntrantRepository distributionRepo;
    private final AdherentRepository adherentRepo;
    private final CampagneRepository campagneRepo;
    private final JournalService journal;

    public List<Intrant> lister() { return intrantRepo.findAll(Sort.by("nom")); }

    public Intrant trouver(Long id) {
        return intrantRepo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Intrant introuvable."));
    }

    @Transactional
    public Intrant enregistrer(Intrant i) {
        Intrant saved = intrantRepo.save(i);
        journal.log("INTRANT_ENREGISTRE", saved.getNom());
        return saved;
    }

    @Transactional
    public void supprimer(Long id) {
        Intrant i = trouver(id);
        intrantRepo.delete(i);
        intrantRepo.flush();
        journal.log("INTRANT_SUPPRIME", i.getNom());
    }

    public List<DistributionIntrant> distributions() { return distributionRepo.findAllByOrderByDateDistributionDesc(); }

    @Transactional
    public DistributionIntrant distribuer(DistributionForm f) {
        Campagne c = campagneRepo.findById(f.getCampagneId())
                .orElseThrow(() -> new RessourceIntrouvableException("Campagne introuvable."));
        RecolteService.verifierCampagneOuverte(c);        // R3
        Intrant intrant = trouver(f.getIntrantId());
        if (f.getQuantite() > intrant.getQuantiteStock()) {
            throw new RegleGestionException("Stock insuffisant pour « " + intrant.getNom() + " » : "
                    + intrant.getQuantiteStock() + " disponible(s), " + f.getQuantite() + " demandé(s).");
        }
        Adherent a = adherentRepo.findById(f.getAdherentId())
                .orElseThrow(() -> new RessourceIntrouvableException("Adhérent introuvable."));
        DistributionIntrant d = new DistributionIntrant();
        d.setAdherent(a);
        d.setIntrant(intrant);
        d.setCampagne(c);
        d.setQuantite(f.getQuantite());
        d.setMontant(intrant.getPrixUnitaire().multiply(BigDecimal.valueOf(f.getQuantite()))); // crédit figé
        d.setDateDistribution(f.getDateDistribution());
        intrant.setQuantiteStock(intrant.getQuantiteStock() - f.getQuantite());
        intrantRepo.save(intrant);
        distributionRepo.save(d);
        journal.log("INTRANT_DISTRIBUE", f.getQuantite() + " x " + intrant.getNom() + " à " + a.getNomComplet());
        return d;
    }

    @Transactional
    public void annulerDistribution(Long id) {
        DistributionIntrant d = distributionRepo.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Distribution introuvable."));
        RecolteService.verifierCampagneOuverte(d.getCampagne());
        Intrant i = d.getIntrant();
        i.setQuantiteStock(i.getQuantiteStock() + d.getQuantite());
        intrantRepo.save(i);
        distributionRepo.delete(d);
        journal.log("DISTRIBUTION_ANNULEE", "id " + id);
    }
}
