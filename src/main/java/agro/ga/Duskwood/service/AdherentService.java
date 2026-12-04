package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdherentService {
    private static final Set<String> TRIS = Set.of("nom", "prenom", "matricule", "village", "dateAdhesion");
    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;

    private final AdherentRepository repo;
    private final UtilisateurRepository utilisateurRepo;
    private final RecolteRepository recolteRepo;
    private final DistributionIntrantRepository distributionRepo;
    private final RepartitionRevenuRepository repartitionRepo;
    private final JournalService journal;
    private final PasswordEncoder passwordEncoder;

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
        normaliserEtVerifierMatricule(a);
        String username = a.getMatricule();
        Utilisateur compteExistant = utilisateurRepo.findByUsername(username).orElse(null);
        Utilisateur compteAssocie = a.getId() == null ? null : utilisateurRepo.findByAdherent(a).orElse(null);
        if (compteExistant != null && !Objects.equals(compteExistant.getId(), compteAssocie == null ? null : compteAssocie.getId())) {
            throw new RegleGestionException("Un compte existe déjà avec le matricule « " + username + " ».");
        }

        Adherent saved = repo.save(a);
        if (compteAssocie != null && !username.equals(compteAssocie.getUsername())) {
            compteAssocie.setUsername(username);
            utilisateurRepo.save(compteAssocie);
        }
        journal.log("ADHERENT_ENREGISTRE", saved.getMatricule() + " - " + saved.getNomComplet());
        return saved;
    }

    /** Crée atomiquement l'adhérent et son compte ADHERENT ; le matricule sert d'identifiant. */
    @Transactional
    public Adherent enregistrerAvecCompte(Adherent a, String motDePasse) {
        if (a.getId() != null) {
            throw new RegleGestionException("La création d'un compte est réservée à l'ajout d'un nouvel adhérent.");
        }
        if (motDePasse == null || motDePasse.trim().length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new RegleGestionException("Le mot de passe du compte doit contenir au moins 8 caractères.");
        }

        normaliserEtVerifierMatricule(a);
        String username = a.getMatricule();
        if (utilisateurRepo.findByUsername(username).isPresent()) {
            throw new RegleGestionException("Un compte existe déjà avec le matricule « " + username + " ».");
        }

        Adherent saved = repo.save(a);
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username);
        utilisateur.setPassword(passwordEncoder.encode(motDePasse));
        utilisateur.setRole(Role.ADHERENT);
        utilisateur.setAdherent(saved);
        utilisateurRepo.save(utilisateur);

        journal.log("ADHERENT_ET_COMPTE_CREES", saved.getMatricule() + " - " + saved.getNomComplet());
        return saved;
    }

    private void normaliserEtVerifierMatricule(Adherent a) {
        if (a.getMatricule() != null) {
            a.setMatricule(a.getMatricule().trim());
        }
        repo.findByMatricule(a.getMatricule()).ifPresent(existant -> {
            if (!Objects.equals(existant.getId(), a.getId())) {
                throw new RegleGestionException("Le matricule " + a.getMatricule() + " existe déjà.");
            }
        });
    }

    @Transactional
    public void supprimer(Long id) {
        Adherent a = trouver(id);
        utilisateurRepo.findByAdherent(a).ifPresent(utilisateurRepo::delete);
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
