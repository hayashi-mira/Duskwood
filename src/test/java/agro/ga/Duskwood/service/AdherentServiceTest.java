package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.Adherent;
import agro.ga.Duskwood.entity.Role;
import agro.ga.Duskwood.entity.Utilisateur;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.repository.AdherentRepository;
import agro.ga.Duskwood.repository.DistributionIntrantRepository;
import agro.ga.Duskwood.repository.RecolteRepository;
import agro.ga.Duskwood.repository.RepartitionRevenuRepository;
import agro.ga.Duskwood.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdherentServiceTest {
    @Mock AdherentRepository adherentRepository;
    @Mock UtilisateurRepository utilisateurRepository;
    @Mock RecolteRepository recolteRepository;
    @Mock DistributionIntrantRepository distributionRepository;
    @Mock RepartitionRevenuRepository repartitionRepository;
    @Mock JournalService journalService;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks AdherentService service;

    private Adherent adherent;

    @BeforeEach
    void init() {
        adherent = new Adherent();
        adherent.setMatricule("COOP-100");
        adherent.setNom("Mabika");
        adherent.setPrenom("Aline");
        adherent.setTelephone("077123456");
        adherent.setDateAdhesion(LocalDate.now());
    }

    @Test
    void creation_adherent_cree_un_compte_associe_avec_mot_de_passe_encode() {
        when(adherentRepository.findByMatricule("COOP-100")).thenReturn(Optional.empty());
        when(utilisateurRepository.findByUsername("COOP-100")).thenReturn(Optional.empty());
        when(adherentRepository.save(adherent)).thenAnswer(invocation -> {
            adherent.setId(42L);
            return adherent;
        });
        when(passwordEncoder.encode("Secret123!")).thenReturn("$2a$hashed-password");

        service.enregistrerAvecCompte(adherent, "Secret123!");

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(captor.capture());
        Utilisateur utilisateur = captor.getValue();
        assertEquals("COOP-100", utilisateur.getUsername());
        assertEquals("$2a$hashed-password", utilisateur.getPassword());
        assertNotEquals("Secret123!", utilisateur.getPassword());
        assertEquals(Role.ADHERENT, utilisateur.getRole());
        assertEquals(adherent, utilisateur.getAdherent());
    }

    @Test
    void mot_de_passe_trop_court_refuse_sans_creer_de_donnees() {
        assertThrows(RegleGestionException.class, () -> service.enregistrerAvecCompte(adherent, "court"));
        verify(adherentRepository, never()).save(any(Adherent.class));
        verify(utilisateurRepository, never()).save(any(Utilisateur.class));
    }

    @Test
    void matricule_deja_utilise_par_un_compte_refuse_la_creation() {
        when(adherentRepository.findByMatricule("COOP-100")).thenReturn(Optional.empty());
        when(utilisateurRepository.findByUsername("COOP-100")).thenReturn(Optional.of(new Utilisateur()));

        assertThrows(RegleGestionException.class, () -> service.enregistrerAvecCompte(adherent, "Secret123!"));
        verify(adherentRepository, never()).save(any(Adherent.class));
        verify(utilisateurRepository, never()).save(any(Utilisateur.class));
    }

    @Test
    void modification_du_matricule_met_a_jour_l_identifiant_du_compte() {
        adherent.setId(42L);
        adherent.setMatricule(" COOP-200 ");
        Utilisateur compte = new Utilisateur();
        compte.setId(7L);
        compte.setUsername("COOP-100");
        compte.setAdherent(adherent);

        when(adherentRepository.findByMatricule("COOP-200")).thenReturn(Optional.empty());
        when(utilisateurRepository.findByUsername("COOP-200")).thenReturn(Optional.empty());
        when(utilisateurRepository.findByAdherent(adherent)).thenReturn(Optional.of(compte));
        when(adherentRepository.save(adherent)).thenReturn(adherent);

        service.enregistrer(adherent);

        assertEquals("COOP-200", adherent.getMatricule());
        assertEquals("COOP-200", compte.getUsername());
        verify(utilisateurRepository).save(compte);
    }

    @Test
    void suppression_adherent_supprime_aussi_son_compte_associe() {
        adherent.setId(42L);
        Utilisateur compte = new Utilisateur();
        compte.setAdherent(adherent);
        when(adherentRepository.findById(42L)).thenReturn(Optional.of(adherent));
        when(utilisateurRepository.findByAdherent(adherent)).thenReturn(Optional.of(compte));

        service.supprimer(42L);

        verify(utilisateurRepository).delete(compte);
        verify(adherentRepository).delete(adherent);
        verify(adherentRepository).flush();
    }
}
