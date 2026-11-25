package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface CultureRepository extends JpaRepository<Culture, Long> {
    boolean existsByNomIgnoreCase(String nom);
    Optional<Culture> findByNomIgnoreCase(String nom);
}
