package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface RecolteRepository extends JpaRepository<Recolte, Long> {
    List<Recolte> findByCampagne(Campagne campagne);
    List<Recolte> findByAdherentOrderByDateLivraisonDesc(Adherent adherent);

    @Query("select r from Recolte r where lower(r.adherent.nom) like lower(concat('%', :q, '%')) "
         + "or lower(r.adherent.prenom) like lower(concat('%', :q, '%')) "
         + "or lower(r.culture.nom) like lower(concat('%', :q, '%'))")
    Page<Recolte> rechercher(@Param("q") String q, Pageable pageable);
}
