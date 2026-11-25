package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor
public class Adherent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Le matricule est obligatoire")
    @Column(unique = true, nullable = false)
    private String matricule;
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;
    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^[0-9+ ]{8,15}$", message = "Téléphone invalide (8 à 15 chiffres)")
    private String telephone;
    private String village;
    @NotNull(message = "La date d'adhésion est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateAdhesion;

    public String getNomComplet() { return nom + " " + prenom; }
}
