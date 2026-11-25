package agro.ga.Duskwood.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DistributionForm {
    @NotNull(message = "Choisissez un adhérent") private Long adherentId;
    @NotNull(message = "Choisissez un intrant") private Long intrantId;
    @NotNull(message = "Choisissez une campagne") private Long campagneId;
    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être au moins 1")
    private Integer quantite;
    @NotNull(message = "La date est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDistribution;
}
