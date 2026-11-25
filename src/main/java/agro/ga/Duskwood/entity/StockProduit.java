package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Getter @Setter @NoArgsConstructor
public class StockProduit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false) @JoinColumn(unique = true)
    private Culture culture;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantiteKg = BigDecimal.ZERO;
}
