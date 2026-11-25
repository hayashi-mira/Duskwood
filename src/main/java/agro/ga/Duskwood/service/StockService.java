package agro.ga.Duskwood.service;

import agro.ga.Duskwood.entity.Culture;
import agro.ga.Duskwood.entity.StockProduit;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.repository.StockProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

/** F3 : stock en entrepôt. Le stock ne peut jamais être négatif. */
@Service
@RequiredArgsConstructor
public class StockService {
    private final StockProduitRepository repo;

    @Transactional
    public void entrer(Culture culture, BigDecimal quantite) {
        StockProduit s = stockDe(culture);
        s.setQuantiteKg(s.getQuantiteKg().add(quantite));
        repo.save(s);
    }

    @Transactional
    public void sortir(Culture culture, BigDecimal quantite) {
        StockProduit s = stockDe(culture);
        if (s.getQuantiteKg().compareTo(quantite) < 0) {
            throw new RegleGestionException("Stock insuffisant pour " + culture.getNom()
                    + " : disponible " + s.getQuantiteKg() + " kg, demandé " + quantite + " kg.");
        }
        s.setQuantiteKg(s.getQuantiteKg().subtract(quantite));
        repo.save(s);
    }

    public List<StockProduit> lister() { return repo.findAll(); }

    public BigDecimal total() {
        return repo.findAll().stream().map(StockProduit::getQuantiteKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private StockProduit stockDe(Culture culture) {
        return repo.findByCulture(culture).orElseGet(() -> {
            StockProduit s = new StockProduit();
            s.setCulture(culture);
            s.setQuantiteKg(BigDecimal.ZERO);
            return s;
        });
    }
}
