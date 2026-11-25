package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Getter @Setter @NoArgsConstructor
public class RepartitionRevenu {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private Campagne campagne;
    @ManyToOne(optional = false) private Adherent adherent;
    @Column(precision = 14, scale = 2) private BigDecimal revenuBrut = BigDecimal.ZERO;
    @Column(precision = 14, scale = 2) private BigDecimal creditIntrants = BigDecimal.ZERO;
    @Column(precision = 14, scale = 2) private BigDecimal revenuNet = BigDecimal.ZERO;
}
