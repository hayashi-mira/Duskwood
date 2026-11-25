package agro.ga.Duskwood.repository;

import agro.ga.Duskwood.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface JournalActionRepository extends JpaRepository<JournalAction, Long> {
    List<JournalAction> findTop10ByOrderByDateActionDesc();
}
