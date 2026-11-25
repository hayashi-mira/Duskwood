package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.service.AdherentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.security.Principal;

/** Espace personnel de l'adhérent : lecture seule de ses propres données. */
@Controller
@RequestMapping("/mon-espace")
@RequiredArgsConstructor
public class MonEspaceController {
    private final AdherentService service;

    @GetMapping
    public String espace(Principal principal, Model model) {
        model.addAttribute("e", service.espace(principal.getName()));
        return "mon-espace";
    }
}
