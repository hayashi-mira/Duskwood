package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor
public class Recolte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private Adherent adherent;
    @ManyToOne(optional = false) private Culture culture;
    @ManyToOne(optional = false) private Campagne campagne;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantiteKg;
    private LocalDate dateLivraison;
}
