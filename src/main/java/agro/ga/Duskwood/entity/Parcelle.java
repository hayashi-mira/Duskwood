package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Getter @Setter @NoArgsConstructor
public class Parcelle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String reference;
    @Column(precision = 10, scale = 2)
    private BigDecimal superficieHa;
    private String localisation;
    @ManyToOne(optional = false) private Adherent adherent;
    @ManyToOne(optional = false) private Culture culture;
}
