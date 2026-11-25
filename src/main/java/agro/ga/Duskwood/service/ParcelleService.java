package agro.ga.Duskwood.service;

import agro.ga.Duskwood.dto.ParcelleForm;
import agro.ga.Duskwood.entity.Parcelle;
import agro.ga.Duskwood.exception.RessourceIntrouvableException;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParcelleService {
    private final ParcelleRepository repo;
    private final AdherentRepository adherentRepo;
    private final CultureRepository cultureRepo;
    private final JournalService journal;

    public List<Parcelle> lister() { return repo.findAll(); }

    public Parcelle trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Parcelle introuvable."));
    }

    public ParcelleForm versForm(Long id) {
        Parcelle p = trouver(id);
        ParcelleForm f = new ParcelleForm();
        f.setId(p.getId());
        f.setReference(p.getReference());
        f.setSuperficieHa(p.getSuperficieHa());
        f.setLocalisation(p.getLocalisation());
        f.setAdherentId(p.getAdherent().getId());
        f.setCultureId(p.getCulture().getId());
        return f;
    }

    @Transactional
    public Parcelle enregistrer(ParcelleForm f) {
        Parcelle p = f.getId() == null ? new Parcelle() : trouver(f.getId());
        p.setReference(f.getReference());
        p.setSuperficieHa(f.getSuperficieHa());
        p.setLocalisation(f.getLocalisation());
        p.setAdherent(adherentRepo.findById(f.getAdherentId())
                .orElseThrow(() -> new RessourceIntrouvableException("Adhérent introuvable.")));
        p.setCulture(cultureRepo.findById(f.getCultureId())
                .orElseThrow(() -> new RessourceIntrouvableException("Culture introuvable.")));
        repo.save(p);
        journal.log("PARCELLE_ENREGISTREE", p.getReference());
        return p;
    }

    @Transactional
    public void supprimer(Long id) {
        Parcelle p = trouver(id);
        repo.delete(p);
        journal.log("PARCELLE_SUPPRIMEE", p.getReference());
    }
}
