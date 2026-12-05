package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.Adherent;
import agro.ga.Duskwood.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);
    Optional<Utilisateur> findByAdherent(Adherent adherent);
    List<Utilisateur> findAllByOrderByUsernameAsc();
}
