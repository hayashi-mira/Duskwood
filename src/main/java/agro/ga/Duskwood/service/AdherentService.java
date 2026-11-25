package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdherentService {
    private static final Set<String> TRIS = Set.of("nom", "prenom", "matricule", "village", "dateAdhesion");

    private final AdherentRepository repo;
    private final UtilisateurRepository utilisateurRepo;
    private final RecolteRepository recolteRepo;
    private final DistributionIntrantRepository distributionRepo;
    private final RepartitionRevenuRepository repartitionRepo;
    private final JournalService journal;

    /** S3 : recherche, tri et pagination. */
    public Page<Adherent> rechercher(String q, int page, String tri, String dir) {
        Sort.Direction d = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String champ = TRIS.contains(tri) ? tri : "nom";
        return repo.rechercher(q == null ? "" : q.trim(), PageRequest.of(Math.max(page, 0), 10, Sort.by(d, champ)));
    }

    public List<Adherent> lister() { return repo.findAll(Sort.by("nom")); }

    public Adherent trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Adhérent introuvable (id " + id + ")."));
    }

    @Transactional
    public Adherent enregistrer(Adherent a) {
        repo.findByMatricule(a.getMatricule()).ifPresent(existant -> {
            if (!existant.getId().equals(a.getId())) {
                throw new RegleGestionException("Le matricule " + a.getMatricule() + " existe déjà.");
            }
        });
        Adherent saved = repo.save(a);
        journal.log("ADHERENT_ENREGISTRE", saved.getMatricule() + " - " + saved.getNomComplet());
        return saved;
    }

    @Transactional
    public void supprimer(Long id) {
        Adherent a = trouver(id);
        repo.delete(a);
        repo.flush();
        journal.log("ADHERENT_SUPPRIME", a.getMatricule() + " - " + a.getNomComplet());
    }

    /** Données de l'espace personnel d'un adhérent (lecture seule). */
    public Espace espace(String username) {
        Utilisateur u = utilisateurRepo.findByUsername(username)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable."));
        Adherent a = u.getAdherent();
        if (a == null) throw new RessourceIntrouvableException("Aucun adhérent n'est associé à ce compte.");
        return new Espace(a, recolteRepo.findByAdherentOrderByDateLivraisonDesc(a),
                distributionRepo.findByAdherentOrderByDateDistributionDesc(a), repartitionRepo.findByAdherent(a));
    }

    @Value
    public static class Espace {
        Adherent adherent;
        List<Recolte> recoltes;
        List<DistributionIntrant> distributions;
        List<RepartitionRevenu> repartitions;
    }
}
