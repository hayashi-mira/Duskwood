package agro.ga.Duskwood.dto;

import agro.ga.Duskwood.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UtilisateurForm {
    private Long id;
    private String username;
    private String motDePasse;
    private Role role;
    private Long adherentId;
}
