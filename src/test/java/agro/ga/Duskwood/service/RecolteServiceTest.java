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
class RecolteServiceTest {
    @Mock RecolteRepository recolteRepo;
    @Mock AdherentRepository adherentRepo;
    @Mock CultureRepository cultureRepo;
    @Mock CampagneRepository campagneRepo;
    @Mock StockService stockService;
    @Mock JournalService journal;
    @InjectMocks RecolteService service;

    private Adherent adherent; private Culture culture; private Campagne campagne;

    @BeforeEach
    void init() {
        adherent = new Adherent(); adherent.setId(1L); adherent.setNom("Moussavou"); adherent.setPrenom("Pierre");
        culture = new Culture(); culture.setId(1L); culture.setNom("Cacao");
        campagne = new Campagne(); campagne.setId(1L); campagne.setLibelle("Campagne 2026");
        when(adherentRepo.findById(1L)).thenReturn(Optional.of(adherent));
        when(cultureRepo.findById(1L)).thenReturn(Optional.of(culture));
        when(campagneRepo.findById(1L)).thenReturn(Optional.of(campagne));
    }

    private RecolteForm form() {
        RecolteForm f = new RecolteForm();
        f.setAdherentId(1L); f.setCultureId(1L); f.setCampagneId(1L);
        f.setQuantiteKg(new BigDecimal("50")); f.setDateLivraison(LocalDate.now());
        return f;
    }

    @Test
    void campagne_cloturee_refuse_la_saisie_R3() {
        campagne.setCloturee(true);
        assertThrows(RegleGestionException.class, () -> service.enregistrer(form()));
        verify(recolteRepo, never()).save(any());
        verify(stockService, never()).entrer(any(), any());
    }

    @Test
    void recolte_enregistree_alimente_le_stock() {
        service.enregistrer(form());
        verify(recolteRepo).save(any(Recolte.class));
        verify(stockService).entrer(culture, new BigDecimal("50"));
    }
}
