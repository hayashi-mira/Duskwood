package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface RepartitionRevenuRepository extends JpaRepository<RepartitionRevenu, Long> {
    List<RepartitionRevenu> findByCampagne(Campagne campagne);
    List<RepartitionRevenu> findByAdherent(Adherent adherent);
}
