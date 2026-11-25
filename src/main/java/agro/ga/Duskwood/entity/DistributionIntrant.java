package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor
public class DistributionIntrant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private Adherent adherent;
    @ManyToOne(optional = false) private Intrant intrant;
    @ManyToOne(optional = false) private Campagne campagne;
    private int quantite;
    /** Montant du crédit, figé au prix du jour de la distribution. */
    @Column(precision = 12, scale = 2)
    private BigDecimal montant;
    private LocalDate dateDistribution;
}
