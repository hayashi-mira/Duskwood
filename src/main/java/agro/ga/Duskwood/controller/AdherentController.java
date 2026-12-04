package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.entity.Adherent;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.service.AdherentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/adherents")
@RequiredArgsConstructor
public class AdherentController extends BaseController {
    private final AdherentService service;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "nom") String tri, @RequestParam(defaultValue = "asc") String dir,
                        Model model) {
        model.addAttribute("page", service.rechercher(q, page, tri, dir));
        model.addAttribute("q", q);
        model.addAttribute("tri", tri);
        model.addAttribute("dir", dir);
        return "adherents/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        Adherent a = new Adherent();
        a.setDateAdhesion(LocalDate.now());
        model.addAttribute("adherent", a);
        return "adherents/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("adherent", service.trouver(id));
        return "adherents/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("adherent") Adherent adherent, BindingResult br,
                              @RequestParam(required = false) String motDePasse, RedirectAttributes ra) {
        if (br.hasErrors()) return "adherents/form";
        try {
            if (adherent.getId() == null) {
                service.enregistrerAvecCompte(adherent, motDePasse);
                ra.addFlashAttribute("succes", "Adhérent enregistré. Son compte utilise le matricule comme identifiant.");
            } else {
                service.enregistrer(adherent);
                ra.addFlashAttribute("succes", "Adhérent enregistré.");
            }
        } catch (RegleGestionException e) {
            br.reject("regle", e.getMessage());
            return "adherents/form";
        }
        return "redirect:/adherents";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.supprimer(id), "Adhérent supprimé.", ra, "/adherents");
    }
}
