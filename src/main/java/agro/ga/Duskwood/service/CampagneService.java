package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.*;
import agro.ga.Duskwood.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/** F6 et F7 : clôture de campagne, répartition des revenus et bilan. */
@Service
@RequiredArgsConstructor
public class CampagneService {
    private final CampagneRepository campagneRepo;
    private final RecolteRepository recolteRepo;
    private final VenteRepository venteRepo;
    private final DistributionIntrantRepository distributionRepo;
    private final RepartitionRevenuRepository repartitionRepo;
    private final JournalService journal;

    public List<Campagne> lister() { return campagneRepo.findAllByOrderByDateDebutDesc(); }
    public List<Campagne> ouvertes() { return campagneRepo.findByClotureeFalseOrderByDateDebutDesc(); }

    public Campagne trouver(Long id) {
        return campagneRepo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Campagne introuvable."));
    }

    @Transactional
    public Campagne enregistrer(Campagne c) {
        if (c.getDateFin().isBefore(c.getDateDebut())) {
            throw new RegleGestionException("La date de fin doit être postérieure à la date de début.");
        }
        if (c.getId() != null && trouver(c.getId()).isCloturee()) {
            throw new RegleGestionException("Une campagne clôturée ne peut plus être modifiée.");
        }
        Campagne saved = campagneRepo.save(c);
        journal.log("CAMPAGNE_ENREGISTREE", saved.getLibelle());
        return saved;
    }

    /** Clôture : calcule et fige la répartition, puis verrouille la campagne (R3). */
    @Transactional
    public List<RepartitionRevenu> cloturer(Long id) {
        Campagne c = trouver(id);
        if (c.isCloturee()) throw new RegleGestionException("Cette campagne est déjà clôturée.");
        List<RepartitionRevenu> repartition = calculerRepartition(c);
        repartitionRepo.saveAll(repartition);
        c.setCloturee(true);
        campagneRepo.save(c);
        journal.log("CAMPAGNE_CLOTUREE", c.getLibelle());
        return repartition;
    }

    /**
     * R1 : revenu d'une culture réparti au prorata des quantités livrées de cette culture.
     * R2 : crédit d'intrants déduit du revenu de l'adhérent.
     */
    public List<RepartitionRevenu> calculerRepartition(Campagne c) {
        List<Recolte> recoltes = recolteRepo.findByCampagne(c);
        List<Vente> ventes = venteRepo.findByCampagne(c);
        List<DistributionIntrant> credits = distributionRepo.findByCampagne(c);

        Map<Long, BigDecimal> totalParCulture = new HashMap<>();
        recoltes.forEach(r -> totalParCulture.merge(r.getCulture().getId(), r.getQuantiteKg(), BigDecimal::add));
        Map<Long, BigDecimal> revenuParCulture = new HashMap<>();
        ventes.forEach(v -> revenuParCulture.merge(v.getCulture().getId(), v.getMontant(), BigDecimal::add));

        Map<Long, Adherent> adherents = new LinkedHashMap<>();
        Map<Long, BigDecimal> brut = new HashMap<>();
        Map<Long, BigDecimal> credit = new HashMap<>();

        for (Recolte r : recoltes) {
            Long aid = r.getAdherent().getId();
            adherents.putIfAbsent(aid, r.getAdherent());
            BigDecimal total = totalParCulture.get(r.getCulture().getId());
            BigDecimal revenu = revenuParCulture.getOrDefault(r.getCulture().getId(), BigDecimal.ZERO);
            BigDecimal part = revenu.multiply(r.getQuantiteKg()).divide(total, 2, RoundingMode.HALF_UP);
            brut.merge(aid, part, BigDecimal::add);
        }
        for (DistributionIntrant d : credits) {
            Long aid = d.getAdherent().getId();
            adherents.putIfAbsent(aid, d.getAdherent());
            credit.merge(aid, d.getMontant(), BigDecimal::add);
        }

        List<RepartitionRevenu> resultat = new ArrayList<>();
        adherents.forEach((aid, a) -> {
            RepartitionRevenu rr = new RepartitionRevenu();
            rr.setCampagne(c);
            rr.setAdherent(a);
            rr.setRevenuBrut(brut.getOrDefault(aid, BigDecimal.ZERO));
            rr.setCreditIntrants(credit.getOrDefault(aid, BigDecimal.ZERO));
            rr.setRevenuNet(rr.getRevenuBrut().subtract(rr.getCreditIntrants()));
            resultat.add(rr);
        });
        return resultat;
    }

    /** F7 : bilan de campagne (aperçu si la campagne est encore ouverte). */
    public Bilan bilan(Long id) {
        Campagne c = trouver(id);
        List<Recolte> recoltes = recolteRepo.findByCampagne(c);
        List<Vente> ventes = venteRepo.findByCampagne(c);
        BigDecimal credits = distributionRepo.findByCampagne(c).stream()
                .map(DistributionIntrant::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<RepartitionRevenu> rep = c.isCloturee() ? repartitionRepo.findByCampagne(c) : calculerRepartition(c);

        Map<String, BigDecimal> parCulture = new TreeMap<>();
        recoltes.forEach(r -> parCulture.merge(r.getCulture().getNom(), r.getQuantiteKg(), BigDecimal::add));

        return new Bilan(c,
                recoltes.stream().map(Recolte::getQuantiteKg).reduce(BigDecimal.ZERO, BigDecimal::add),
                ventes.stream().map(Vente::getQuantiteKg).reduce(BigDecimal.ZERO, BigDecimal::add),
                ventes.stream().map(Vente::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add),
                credits,
                rep.stream().map(RepartitionRevenu::getRevenuNet).reduce(BigDecimal.ZERO, BigDecimal::add),
                rep, new ArrayList<>(parCulture.keySet()), new ArrayList<>(parCulture.values()));
    }

    @Value
    public static class Bilan {
        Campagne campagne;
        BigDecimal recolteKg;
        BigDecimal venduKg;
        BigDecimal chiffreAffaires;
        BigDecimal credits;
        BigDecimal netTotal;
        List<RepartitionRevenu> repartitions;
        List<String> cultures;
        List<BigDecimal> quantites;
    }
}
