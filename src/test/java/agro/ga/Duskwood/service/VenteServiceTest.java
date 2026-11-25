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
class VenteServiceTest {
    @Mock VenteRepository venteRepo;
    @Mock CultureRepository cultureRepo;
    @Mock CampagneRepository campagneRepo;
    @Mock StockService stockService;
    @Mock JournalService journal;
    @InjectMocks VenteService service;

    private Culture culture; private Campagne campagne;

    @BeforeEach
    void init() {
        culture = new Culture(); culture.setId(1L); culture.setNom("Cacao");
        campagne = new Campagne(); campagne.setId(1L); campagne.setLibelle("Campagne 2026");
        when(cultureRepo.findById(1L)).thenReturn(Optional.of(culture));
        when(campagneRepo.findById(1L)).thenReturn(Optional.of(campagne));
    }

    private VenteForm form() {
        VenteForm f = new VenteForm();
        f.setCampagneId(1L); f.setCultureId(1L); f.setAcheteur("Société Gabon Cacao");
        f.setQuantiteKg(new BigDecimal("100")); f.setPrixUnitaireKg(new BigDecimal("1200"));
        f.setDateVente(LocalDate.now());
        return f;
    }

    @Test
    void campagne_cloturee_refuse_la_vente_R3() {
        campagne.setCloturee(true);
        assertThrows(RegleGestionException.class, () -> service.vendre(form()));
        verify(venteRepo, never()).save(any());
    }

    @Test
    void vente_decremente_le_stock_et_calcule_le_montant() {
        Vente v = service.vendre(form());
        verify(stockService).sortir(culture, new BigDecimal("100"));
        assertEquals(0, new BigDecimal("120000").compareTo(v.getMontant()));
    }
}
