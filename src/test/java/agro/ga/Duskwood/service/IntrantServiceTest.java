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
class IntrantServiceTest {
    @Mock IntrantRepository intrantRepo;
    @Mock DistributionIntrantRepository distributionRepo;
    @Mock AdherentRepository adherentRepo;
    @Mock CampagneRepository campagneRepo;
    @Mock JournalService journal;
    @InjectMocks IntrantService service;

    private Intrant npk; private Adherent adherent; private Campagne campagne;

    @BeforeEach
    void init() {
        npk = new Intrant(); npk.setId(1L); npk.setNom("Engrais NPK"); npk.setType("ENGRAIS");
        npk.setPrixUnitaire(new BigDecimal("18000")); npk.setQuantiteStock(10);
        adherent = new Adherent(); adherent.setId(1L); adherent.setNom("Nzamba"); adherent.setPrenom("Julie");
        campagne = new Campagne(); campagne.setId(1L); campagne.setLibelle("Campagne 2026");
        when(intrantRepo.findById(1L)).thenReturn(Optional.of(npk));
        when(adherentRepo.findById(1L)).thenReturn(Optional.of(adherent));
        when(campagneRepo.findById(1L)).thenReturn(Optional.of(campagne));
    }

    private DistributionForm form(int quantite) {
        DistributionForm f = new DistributionForm();
        f.setAdherentId(1L); f.setIntrantId(1L); f.setCampagneId(1L);
        f.setQuantite(quantite); f.setDateDistribution(LocalDate.now());
        return f;
    }

    @Test
    void stock_d_intrant_insuffisant_est_refuse() {
        assertThrows(RegleGestionException.class, () -> service.distribuer(form(11)));
        verify(distributionRepo, never()).save(any());
    }

    @Test
    void credit_calcule_et_stock_decremente() {
        DistributionIntrant d = service.distribuer(form(2));
        assertEquals(0, new BigDecimal("36000").compareTo(d.getMontant()));
        assertEquals(8, npk.getQuantiteStock());
    }
}
