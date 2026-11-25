package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.Culture;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.CultureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CultureService {
    private final CultureRepository repo;
    private final JournalService journal;

    public List<Culture> lister() { return repo.findAll(Sort.by("nom")); }

    public Culture trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Culture introuvable."));
    }

    @Transactional
    public Culture enregistrer(Culture c) {
        repo.findByNomIgnoreCase(c.getNom()).ifPresent(e -> {
            if (!e.getId().equals(c.getId())) throw new RegleGestionException("Cette culture existe déjà.");
        });
        Culture saved = repo.save(c);
        journal.log("CULTURE_ENREGISTREE", saved.getNom());
        return saved;
    }

    @Transactional
    public void supprimer(Long id) {
        Culture c = trouver(id);
        repo.delete(c);
        repo.flush();
        journal.log("CULTURE_SUPPRIMEE", c.getNom());
    }
}
