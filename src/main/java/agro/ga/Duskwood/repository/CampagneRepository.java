package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface CampagneRepository extends JpaRepository<Campagne, Long> {
    List<Campagne> findAllByOrderByDateDebutDesc();
    List<Campagne> findByClotureeFalseOrderByDateDebutDesc();
}
