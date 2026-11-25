package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor
public class Vente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private Campagne campagne;
    @ManyToOne(optional = false) private Culture culture;
    @Column(nullable = false)
    private String acheteur;
    @Column(precision = 12, scale = 2)
    private BigDecimal quantiteKg;
    @Column(precision = 12, scale = 2)
    private BigDecimal prixUnitaireKg;
    private LocalDate dateVente;

    public BigDecimal getMontant() { return quantiteKg.multiply(prixUnitaireKg); }
}
