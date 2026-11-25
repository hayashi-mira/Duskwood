package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/** S8 : journal des actions importantes (qui, quoi, quand). */
@Entity @Getter @Setter @NoArgsConstructor
public class JournalAction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String utilisateur;
    private String action;
    @Column(length = 500)
    private String detail;
    private LocalDateTime dateAction;
}
