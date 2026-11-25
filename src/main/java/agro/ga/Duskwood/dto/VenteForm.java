package agro.ga.Duskwood.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class VenteForm {
    @NotNull(message = "Choisissez une campagne") private Long campagneId;
    @NotNull(message = "Choisissez une culture") private Long cultureId;
    @NotBlank(message = "L'acheteur est obligatoire") private String acheteur;
    @NotNull(message = "La quantité est obligatoire")
    @DecimalMin(value = "0.01", message = "La quantité doit être positive")
    private BigDecimal quantiteKg;
    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix doit être positif")
    private BigDecimal prixUnitaireKg;
    @NotNull(message = "La date est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateVente;
}
