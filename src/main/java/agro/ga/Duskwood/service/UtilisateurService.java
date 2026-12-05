package agro.ga.Duskwood.service;

import agro.ga.Duskwood.dto.UtilisateurForm;
import agro.ga.Duskwood.entity.Adherent;
import agro.ga.Duskwood.entity.Role;
import agro.ga.Duskwood.entity.Utilisateur;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.exception.RessourceIntrouvableException;
import agro.ga.Duskwood.repository.AdherentRepository;
import agro.ga.Duskwood.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UtilisateurService {
    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;

    private final UtilisateurRepository utilisateurRepository;
    private final AdherentRepository adherentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalService journal;

    @Transactional(readOnly = true)
    public List<Utilisateur> lister() {
        return utilisateurRepository.findAllByOrderByUsernameAsc();
    }

    @Transactional(readOnly = true)
    public UtilisateurForm formulaire(Long id) {
        if (id == null) {
            UtilisateurForm form = new UtilisateurForm();
            form.setRole(Role.ADHERENT);
            return form;
        }

        Utilisateur utilisateur = trouver(id);
        UtilisateurForm form = new UtilisateurForm();
        form.setId(utilisateur.getId());
        form.setUsername(utilisateur.getUsername());
        form.setRole(utilisateur.getRole());
        if (utilisateur.getAdherent() != null) {
            form.setAdherentId(utilisateur.getAdherent().getId());
        }
        return form;
    }

    @Transactional
    public Utilisateur enregistrer(UtilisateurForm form) {
        String username = form.getUsername() == null ? "" : form.getUsername().trim();
        if (username.isBlank()) {
            throw new RegleGestionException("L'identifiant est obligatoire.");
        }
        if (form.getRole() == null) {
            throw new RegleGestionException("Le rôle est obligatoire.");
        }

        Utilisateur utilisateur = form.getId() == null ? new Utilisateur() : trouver(form.getId());
        utilisateurRepository.findByUsername(username).ifPresent(existant -> {
            if (!existant.getId().equals(form.getId())) {
                throw new RegleGestionException("Cet identifiant est déjà utilisé.");
            }
        });

        Adherent adherent = null;
        if (form.getRole() == Role.ADHERENT) {
            if (form.getAdherentId() == null) {
                throw new RegleGestionException("Un compte adhérent doit être associé à un adhérent.");
            }
            adherent = adherentRepository.findById(form.getAdherentId())
                    .orElseThrow(() -> new RessourceIntrouvableException("Adhérent introuvable."));
            Adherent adherentSelectionne = adherent;
            utilisateurRepository.findByAdherent(adherentSelectionne).ifPresent(compte -> {
                if (!compte.getId().equals(form.getId())) {
                    throw new RegleGestionException("Cet adhérent possède déjà un compte utilisateur.");
                }
            });
        }

        String motDePasse = form.getMotDePasse();
        if (utilisateur.getId() == null) {
            if (motDePasse == null || motDePasse.trim().length() < LONGUEUR_MIN_MOT_DE_PASSE) {
                throw new RegleGestionException("Le mot de passe doit contenir au moins 8 caractères.");
            }
            utilisateur.setPassword(passwordEncoder.encode(motDePasse));
        } else if (motDePasse != null && !motDePasse.isBlank()) {
            if (motDePasse.trim().length() < LONGUEUR_MIN_MOT_DE_PASSE) {
                throw new RegleGestionException("Le nouveau mot de passe doit contenir au moins 8 caractères.");
            }
            utilisateur.setPassword(passwordEncoder.encode(motDePasse));
        }

        utilisateur.setUsername(username);
        utilisateur.setRole(form.getRole());
        utilisateur.setAdherent(adherent);
        Utilisateur sauvegarde = utilisateurRepository.save(utilisateur);
        journal.log("UTILISATEUR_ENREGISTRE", sauvegarde.getUsername() + " - " + sauvegarde.getRole());
        return sauvegarde;
    }

    @Transactional
    public void basculerActivation(Long id, String utilisateurConnecte) {
        Utilisateur utilisateur = trouver(id);
        if (utilisateur.getUsername().equals(utilisateurConnecte)) {
            throw new RegleGestionException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        utilisateur.setActif(!utilisateur.isActif());
        utilisateurRepository.save(utilisateur);
        journal.log(utilisateur.isActif() ? "UTILISATEUR_ACTIVE" : "UTILISATEUR_DESACTIVE", utilisateur.getUsername());
    }

    private Utilisateur trouver(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable."));
    }
}
