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
class StockServiceTest {
    @Mock StockProduitRepository repo;
    @InjectMocks StockService service;

    private Culture cacao;
    private StockProduit stock;

    @BeforeEach
    void init() {
        cacao = new Culture(); cacao.setId(1L); cacao.setNom("Cacao");
        stock = new StockProduit(); stock.setCulture(cacao); stock.setQuantiteKg(new BigDecimal("100"));
        when(repo.findByCulture(cacao)).thenReturn(Optional.of(stock));
    }

    @Test
    void sortie_superieure_au_stock_est_refusee() {
        assertThrows(RegleGestionException.class, () -> service.sortir(cacao, new BigDecimal("150")));
        assertEquals(0, new BigDecimal("100").compareTo(stock.getQuantiteKg()));
    }

    @Test
    void entree_incremente_le_stock() {
        service.entrer(cacao, new BigDecimal("50"));
        assertEquals(0, new BigDecimal("150").compareTo(stock.getQuantiteKg()));
        verify(repo).save(stock);
    }
}
