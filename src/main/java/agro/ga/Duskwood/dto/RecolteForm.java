package agro.ga.Duskwood.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecolteForm {
    private Long id;
    @NotNull(message = "Choisissez un adhérent") private Long adherentId;
    @NotNull(message = "Choisissez une culture") private Long cultureId;
    @NotNull(message = "Choisissez une campagne") private Long campagneId;
    @NotNull(message = "La quantité est obligatoire")
    @DecimalMin(value = "0.01", message = "La quantité doit être positive")
    private BigDecimal quantiteKg;
    @NotNull(message = "La date de livraison est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLivraison;
}
