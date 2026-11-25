package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Culture {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Le nom de la culture est obligatoire")
    @Column(unique = true, nullable = false)
    private String nom;
}
