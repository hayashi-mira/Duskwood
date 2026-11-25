package agro.ga.Duskwood.service;

import agro.ga.Duskwood.dto.VenteForm;
import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** F5 : ventes collectives aux acheteurs. */
@Service
@RequiredArgsConstructor
public class VenteService {
    private final VenteRepository venteRepo;
    private final CultureRepository cultureRepo;
    private final CampagneRepository campagneRepo;
    private final StockService stockService;
    private final JournalService journal;

    public List<Vente> lister() { return venteRepo.findAllByOrderByDateVenteDesc(); }

    @Transactional
    public Vente vendre(VenteForm f) {
        Campagne c = campagneRepo.findById(f.getCampagneId())
                .orElseThrow(() -> new RessourceIntrouvableException("Campagne introuvable."));
        RecolteService.verifierCampagneOuverte(c);        // R3
        Culture culture = cultureRepo.findById(f.getCultureId())
                .orElseThrow(() -> new RessourceIntrouvableException("Culture introuvable."));
        stockService.sortir(culture, f.getQuantiteKg());  // refuse si stock insuffisant
        Vente v = new Vente();
        v.setCampagne(c);
        v.setCulture(culture);
        v.setAcheteur(f.getAcheteur());
        v.setQuantiteKg(f.getQuantiteKg());
        v.setPrixUnitaireKg(f.getPrixUnitaireKg());
        v.setDateVente(f.getDateVente());
        venteRepo.save(v);
        journal.log("VENTE_ENREGISTREE", f.getQuantiteKg() + " kg de " + culture.getNom() + " à " + f.getAcheteur());
        return v;
    }

    @Transactional
    public void annuler(Long id) {
        Vente v = venteRepo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Vente introuvable."));
        RecolteService.verifierCampagneOuverte(v.getCampagne());
        stockService.entrer(v.getCulture(), v.getQuantiteKg()); // le stock est restitué
        venteRepo.delete(v);
        journal.log("VENTE_ANNULEE", "id " + id);
    }
}
