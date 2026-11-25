package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface AdherentRepository extends JpaRepository<Adherent, Long> {
    Optional<Adherent> findByMatricule(String matricule);

    @Query("select a from Adherent a where lower(a.nom) like lower(concat('%', :q, '%')) "
         + "or lower(a.prenom) like lower(concat('%', :q, '%')) "
         + "or lower(a.matricule) like lower(concat('%', :q, '%')) "
         + "or lower(a.village) like lower(concat('%', :q, '%'))")
    Page<Adherent> rechercher(@Param("q") String q, Pageable pageable);
}
