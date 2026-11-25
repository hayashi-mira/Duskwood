package agro.ga.Duskwood.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password; // haché avec BCrypt
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
    private boolean actif = true;
    @OneToOne @JoinColumn(name = "adherent_id")
    private Adherent adherent;
}
