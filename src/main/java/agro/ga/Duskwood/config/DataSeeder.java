package agro.ga.Duskwood.config;

import agro.ga.Duskwood.dto.*;
import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.repository.*;
import agro.ga.Duskwood.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Jeu de données de démonstration (créé une seule fois, au premier démarrage). */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UtilisateurRepository utilisateurRepo;
    private final PasswordEncoder encoder;
    private final AdherentService adherentService;
    private final CultureService cultureService;
    private final ParcelleService parcelleService;
    private final CampagneService campagneService;
    private final RecolteService recolteService;
    private final IntrantService intrantService;
    private final VenteService venteService;

    @Override
    public void run(String... args) {
        if (utilisateurRepo.count() > 0) return;

        Culture cacao = cultureService.enregistrer(culture("Cacao"));
        Culture cafe = cultureService.enregistrer(culture("Café"));
        Culture manioc = cultureService.enregistrer(culture("Manioc"));
        cultureService.enregistrer(culture("Banane plantain"));

        Adherent a1 = adherentService.enregistrer(adherent("COOP-001", "Moussavou", "Pierre", "077112233", "Lambaréné"));
        Adherent a2 = adherentService.enregistrer(adherent("COOP-002", "Nzamba", "Julie", "066223344", "Oyem"));
        Adherent a3 = adherentService.enregistrer(adherent("COOP-003", "Mba Obame", "Paul", "074334455", "Mitzic"));
        Adherent a4 = adherentService.enregistrer(adherent("COOP-004", "Ndong", "Sylvie", "062445566", "Bitam"));
        Adherent a5 = adherentService.enregistrer(adherent("COOP-005", "Obiang", "Marc", "077556677", "Ntoum"));

        utilisateur("gestionnaire", "Gestion@2026", Role.GESTIONNAIRE, null);
        utilisateur("magasinier", "Magasin@2026", Role.MAGASINIER, null);
        utilisateur("adh.moussavou", "Adherent@2026", Role.ADHERENT, a1);
        utilisateur("adh.nzamba", "Adherent@2026", Role.ADHERENT, a2);

        parcelleService.enregistrer(parcelle("P-001", "2.5", "Lambaréné nord", a1, cacao));
        parcelleService.enregistrer(parcelle("P-002", "1.8", "Oyem est", a2, cacao));
        parcelleService.enregistrer(parcelle("P-003", "3.0", "Mitzic centre", a3, manioc));
        parcelleService.enregistrer(parcelle("P-004", "1.2", "Bitam sud", a4, cafe));

        Campagne c = new Campagne();
        c.setLibelle("Campagne 2026");
        c.setDateDebut(LocalDate.of(2026, 1, 1));
        c.setDateFin(LocalDate.of(2026, 12, 31));
        c = campagneService.enregistrer(c);

        Intrant semences = new Intrant();
        semences.setNom("Semences de cacao améliorées"); semences.setType("SEMENCE");
        semences.setPrixUnitaire(new BigDecimal("1500")); semences.setQuantiteStock(200);
        intrantService.enregistrer(semences);
        Intrant npk = new Intrant();
        npk.setNom("Engrais NPK 50 kg"); npk.setType("ENGRAIS");
        npk.setPrixUnitaire(new BigDecimal("18000")); npk.setQuantiteStock(40);
        intrantService.enregistrer(npk);
        Intrant phyto = new Intrant();
        phyto.setNom("Produit phytosanitaire cuprique"); phyto.setType("PHYTO");
        phyto.setPrixUnitaire(new BigDecimal("7500")); phyto.setQuantiteStock(30);
        intrantService.enregistrer(phyto);

        recolteService.enregistrer(recolte(a1, cacao, c, "120"));
        recolteService.enregistrer(recolte(a2, cacao, c, "80"));
        recolteService.enregistrer(recolte(a3, manioc, c, "300"));
        recolteService.enregistrer(recolte(a4, cafe, c, "60"));
        recolteService.enregistrer(recolte(a5, cacao, c, "50"));

        intrantService.distribuer(distribution(a1, npk, c, 2));
        intrantService.distribuer(distribution(a2, semences, c, 10));

        venteService.vendre(vente(c, cacao, "Société Gabon Cacao", "150", "1200"));
        venteService.vendre(vente(c, manioc, "Marché de Mont-Bouët", "200", "250"));
    }

    private Culture culture(String nom) { Culture c = new Culture(); c.setNom(nom); return c; }

    private Adherent adherent(String mat, String nom, String prenom, String tel, String village) {
        Adherent a = new Adherent();
        a.setMatricule(mat); a.setNom(nom); a.setPrenom(prenom); a.setTelephone(tel);
        a.setVillage(village); a.setDateAdhesion(LocalDate.of(2025, 6, 1));
        return a;
    }

    private void utilisateur(String login, String mdp, Role role, Adherent a) {
        Utilisateur u = new Utilisateur();
        u.setUsername(login); u.setPassword(encoder.encode(mdp)); u.setRole(role); u.setAdherent(a);
        utilisateurRepo.save(u);
    }

    private ParcelleForm parcelle(String ref, String ha, String loc, Adherent a, Culture c) {
        ParcelleForm f = new ParcelleForm();
        f.setReference(ref); f.setSuperficieHa(new BigDecimal(ha)); f.setLocalisation(loc);
        f.setAdherentId(a.getId()); f.setCultureId(c.getId());
        return f;
    }

    private RecolteForm recolte(Adherent a, Culture cu, Campagne ca, String kg) {
        RecolteForm f = new RecolteForm();
        f.setAdherentId(a.getId()); f.setCultureId(cu.getId()); f.setCampagneId(ca.getId());
        f.setQuantiteKg(new BigDecimal(kg)); f.setDateLivraison(LocalDate.of(2026, 3, 15));
        return f;
    }

    private DistributionForm distribution(Adherent a, Intrant i, Campagne c, int q) {
        DistributionForm f = new DistributionForm();
        f.setAdherentId(a.getId()); f.setIntrantId(i.getId()); f.setCampagneId(c.getId());
        f.setQuantite(q); f.setDateDistribution(LocalDate.of(2026, 2, 10));
        return f;
    }

    private VenteForm vente(Campagne c, Culture cu, String acheteur, String kg, String prix) {
        VenteForm f = new VenteForm();
        f.setCampagneId(c.getId()); f.setCultureId(cu.getId()); f.setAcheteur(acheteur);
        f.setQuantiteKg(new BigDecimal(kg)); f.setPrixUnitaireKg(new BigDecimal(prix));
        f.setDateVente(LocalDate.of(2026, 4, 20));
        return f;
    }
}
