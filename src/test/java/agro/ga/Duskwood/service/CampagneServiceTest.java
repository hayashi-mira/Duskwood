package agro.ga.Duskwood.service;

import agro.ga.Duskwood.dto.*;
import agro.ga.Duskwood.entity.*;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CampagneServiceTest {
    @Mock CampagneRepository campagneRepo;
    @Mock RecolteRepository recolteRepo;
    @Mock VenteRepository venteRepo;
    @Mock DistributionIntrantRepository distributionRepo;
    @Mock RepartitionRevenuRepository repartitionRepo;
    @Mock JournalService journal;
    @InjectMocks CampagneService service;

    private Campagne campagne; private Culture cacao; private Adherent a, b;

    @BeforeEach
    void init() {
        campagne = new Campagne(); campagne.setId(1L); campagne.setLibelle("Campagne 2026");
        cacao = new Culture(); cacao.setId(1L); cacao.setNom("Cacao");
        a = new Adherent(); a.setId(1L); a.setNom("A"); a.setPrenom("a");
        b = new Adherent(); b.setId(2L); b.setNom("B"); b.setPrenom("b");
        when(campagneRepo.findById(1L)).thenReturn(Optional.of(campagne));
    }

    private Recolte recolte(Adherent ad, String kg) {
        Recolte r = new Recolte(); r.setAdherent(ad); r.setCulture(cacao); r.setCampagne(campagne);
        r.setQuantiteKg(new BigDecimal(kg));
        return r;
    }

    @Test
    void repartition_au_prorata_moins_credits_R1_R2() {
        // A livre 60 kg, B livre 40 kg ; vente de 100 kg à 1000 FCFA = 100 000 FCFA
        when(recolteRepo.findByCampagne(campagne)).thenReturn(List.of(recolte(a, "60"), recolte(b, "40")));
        Vente v = new Vente(); v.setCulture(cacao); v.setQuantiteKg(new BigDecimal("100")); v.setPrixUnitaireKg(new BigDecimal("1000"));
        when(venteRepo.findByCampagne(campagne)).thenReturn(List.of(v));
        DistributionIntrant d = new DistributionIntrant(); d.setAdherent(a); d.setMontant(new BigDecimal("10000"));
        when(distributionRepo.findByCampagne(campagne)).thenReturn(List.of(d));

        List<RepartitionRevenu> res = service.calculerRepartition(campagne);

        RepartitionRevenu ra = res.stream().filter(r -> r.getAdherent().getId() == 1L).findFirst().orElseThrow();
        RepartitionRevenu rb = res.stream().filter(r -> r.getAdherent().getId() == 2L).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("60000").compareTo(ra.getRevenuBrut()));
        assertEquals(0, new BigDecimal("50000").compareTo(ra.getRevenuNet()));
        assertEquals(0, new BigDecimal("40000").compareTo(rb.getRevenuNet()));
    }

    @Test
    void double_cloture_est_refusee() {
        campagne.setCloturee(true);
        assertThrows(RegleGestionException.class, () -> service.cloturer(1L));
        verify(repartitionRepo, never()).saveAll(any());
    }
}
