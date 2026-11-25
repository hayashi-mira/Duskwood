package agro.ga.Duskwood.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ParcelleForm {
    private Long id;
    @NotBlank(message = "La référence est obligatoire") private String reference;
    @NotNull(message = "La superficie est obligatoire")
    @DecimalMin(value = "0.01", message = "La superficie doit être positive")
    private BigDecimal superficieHa;
    private String localisation;
    @NotNull(message = "Choisissez un adhérent") private Long adherentId;
    @NotNull(message = "Choisissez une culture") private Long cultureId;
}
