package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.dto.UtilisateurForm;
import agro.ga.Duskwood.entity.Role;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.service.AdherentService;
import agro.ga.Duskwood.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {
    private final UtilisateurService utilisateurService;
    private final AdherentService adherentService;

    @GetMapping
    public String liste(Model model) {
        return afficher(model, utilisateurService.formulaire(null));
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        return afficher(model, utilisateurService.formulaire(id));
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@ModelAttribute("utilisateurForm") UtilisateurForm form,
                              Model model, RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.enregistrer(form);
            redirectAttributes.addFlashAttribute("succes", "Compte utilisateur enregistré.");
            return "redirect:/utilisateurs";
        } catch (RegleGestionException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return afficher(model, form);
        }
    }

    @PostMapping("/{id}/activation")
    public String basculerActivation(@PathVariable Long id, Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.basculerActivation(id, authentication.getName());
            redirectAttributes.addFlashAttribute("succes", "État du compte mis à jour.");
        } catch (RegleGestionException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/utilisateurs";
    }

    private String afficher(Model model, UtilisateurForm form) {
        model.addAttribute("utilisateurForm", form);
        model.addAttribute("utilisateurs", utilisateurService.lister());
        model.addAttribute("adherents", adherentService.lister());
        model.addAttribute("roles", Role.values());
        return "utilisateurs/liste";
    }
}
