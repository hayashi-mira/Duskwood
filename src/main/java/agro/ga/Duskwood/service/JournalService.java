package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.JournalAction;
import agro.ga.Duskwood.repository.JournalActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/** S8 : journalisation des actions importantes (qui, quoi, quand). */
@Slf4j
@Service
@RequiredArgsConstructor
public class JournalService {
    private final JournalActionRepository repo;

    public void log(String action, String detail) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String qui = (auth != null && auth.isAuthenticated()) ? auth.getName() : "système";
        JournalAction j = new JournalAction();
        j.setUtilisateur(qui);
        j.setAction(action);
        j.setDetail(detail);
        j.setDateAction(LocalDateTime.now());
        repo.save(j);
        log.info("[{}] {} - {}", qui, action, detail);
    }
}
