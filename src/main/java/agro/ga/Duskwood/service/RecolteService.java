package agro.ga.Duskwood.service;

import agro.ga.Duskwood.dto.RecolteForm;
import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

/** F2 : récoltes livrées. Chaque opération met à jour le stock dans la même transaction. */
@Service
@RequiredArgsConstructor
public class RecolteService {
    private static final Set<String> TRIS = Set.of("dateLivraison", "quantiteKg", "adherent.nom", "culture.nom");

    private final RecolteRepository recolteRepo;
    private final AdherentRepository adherentRepo;
    private final CultureRepository cultureRepo;
    private final CampagneRepository campagneRepo;
    private final StockService stockService;
    private final JournalService journal;

    public Page<Recolte> rechercher(String q, int page, String tri, String dir) {
        Sort.Direction d = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String champ = TRIS.contains(tri) ? tri : "dateLivraison";
        return recolteRepo.rechercher(q == null ? "" : q.trim(), PageRequest.of(Math.max(page, 0), 10, Sort.by(d, champ)));
    }

    public Recolte trouver(Long id) {
        return recolteRepo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Récolte introuvable."));
    }

    public RecolteForm versForm(Long id) {
        Recolte r = trouver(id);
        RecolteForm f = new RecolteForm();
        f.setId(r.getId());
        f.setAdherentId(r.getAdherent().getId());
        f.setCultureId(r.getCulture().getId());
        f.setCampagneId(r.getCampagne().getId());
        f.setQuantiteKg(r.getQuantiteKg());
        f.setDateLivraison(r.getDateLivraison());
        return f;
    }

    @Transactional
    public Recolte enregistrer(RecolteForm f) {
        Campagne c = campagne(f.getCampagneId());
        verifierCampagneOuverte(c);                       // R3
        Recolte r = new Recolte();
        remplir(r, f, c);
        stockService.entrer(r.getCulture(), r.getQuantiteKg());
        recolteRepo.save(r);
        journal.log("RECOLTE_AJOUT", r.getAdherent().getNomComplet() + " : " + r.getQuantiteKg() + " kg de " + r.getCulture().getNom());
        return r;
    }

    @Transactional
    public Recolte modifier(Long id, RecolteForm f) {
        Recolte r = trouver(id);
        verifierCampagneOuverte(r.getCampagne());         // R3 sur l'ancienne campagne
        Campagne c = campagne(f.getCampagneId());
        verifierCampagneOuverte(c);                       // R3 sur la nouvelle
        stockService.sortir(r.getCulture(), r.getQuantiteKg()); // annule l'effet de l'ancienne saisie
        remplir(r, f, c);
        stockService.entrer(r.getCulture(), r.getQuantiteKg());
        recolteRepo.save(r);
        journal.log("RECOLTE_MODIFIEE", "id " + id);
        return r;
    }

    @Transactional
    public void supprimer(Long id) {
        Recolte r = trouver(id);
        verifierCampagneOuverte(r.getCampagne());
        stockService.sortir(r.getCulture(), r.getQuantiteKg()); // refuse si déjà vendue
        recolteRepo.delete(r);
        journal.log("RECOLTE_SUPPRIMEE", "id " + id);
    }

    private void remplir(Recolte r, RecolteForm f, Campagne c) {
        r.setAdherent(adherentRepo.findById(f.getAdherentId())
                .orElseThrow(() -> new RessourceIntrouvableException("Adhérent introuvable.")));
        r.setCulture(cultureRepo.findById(f.getCultureId())
                .orElseThrow(() -> new RessourceIntrouvableException("Culture introuvable.")));
        r.setCampagne(c);
        r.setQuantiteKg(f.getQuantiteKg());
        r.setDateLivraison(f.getDateLivraison());
    }

    private Campagne campagne(Long id) {
        return campagneRepo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Campagne introuvable."));
    }

    static void verifierCampagneOuverte(Campagne c) {
        if (c.isCloturee()) {
            throw new RegleGestionException("La campagne « " + c.getLibelle() + " » est clôturée : aucune saisie n'est possible.");
        }
    }
}
