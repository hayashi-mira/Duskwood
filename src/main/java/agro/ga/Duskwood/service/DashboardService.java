package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

/** S7 : tableau de bord de synthèse. */
@Service
@RequiredArgsConstructor
public class DashboardService {
    private final AdherentRepository adherentRepo;
    private final ParcelleRepository parcelleRepo;
    private final CampagneRepository campagneRepo;
    private final RecolteRepository recolteRepo;
    private final VenteRepository venteRepo;
    private final DistributionIntrantRepository distributionRepo;
    private final StockService stockService;
    private final JournalActionRepository journalRepo;

    public Synthese synthese() {
        Campagne c = campagneRepo.findByClotureeFalseOrderByDateDebutDesc().stream().findFirst().orElse(null);
        BigDecimal recolte = BigDecimal.ZERO, ca = BigDecimal.ZERO, credits = BigDecimal.ZERO;
        Map<String, BigDecimal> parCulture = new TreeMap<>();
        if (c != null) {
            for (Recolte r : recolteRepo.findByCampagne(c)) {
                recolte = recolte.add(r.getQuantiteKg());
                parCulture.merge(r.getCulture().getNom(), r.getQuantiteKg(), BigDecimal::add);
            }
            for (Vente v : venteRepo.findByCampagne(c)) ca = ca.add(v.getMontant());
            for (DistributionIntrant d : distributionRepo.findByCampagne(c)) credits = credits.add(d.getMontant());
        }
        return new Synthese(adherentRepo.count(), parcelleRepo.count(), stockService.total(), c, recolte, ca, credits,
                new ArrayList<>(parCulture.keySet()), new ArrayList<>(parCulture.values()),
                journalRepo.findTop10ByOrderByDateActionDesc());
    }

    @Value
    public static class Synthese {
        long nbAdherents;
        long nbParcelles;
        BigDecimal stockTotalKg;
        Campagne campagne;
        BigDecimal recolteKg;
        BigDecimal chiffreAffaires;
        BigDecimal creditsEnCours;
        List<String> cultures;
        List<BigDecimal> quantites;
        List<JournalAction> journal;
    }
}
