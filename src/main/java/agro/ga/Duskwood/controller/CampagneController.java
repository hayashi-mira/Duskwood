package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.entity.Campagne;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.service.CampagneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/campagnes")
@RequiredArgsConstructor
public class CampagneController extends BaseController {
    private final CampagneService service;

    @GetMapping
    public String liste(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("campagne", id == null ? new Campagne() : service.trouver(id));
        model.addAttribute("campagnes", service.lister());
        return "campagnes/liste";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("campagne") Campagne campagne, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.enregistrer(campagne);
                ra.addFlashAttribute("succes", "Campagne enregistrée.");
                return "redirect:/campagnes";
            } catch (RegleGestionException e) {
                br.reject("regle", e.getMessage());
            }
        }
        model.addAttribute("campagnes", service.lister());
        return "campagnes/liste";
    }

    @PostMapping("/{id}/cloturer")
    public String cloturer(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.cloturer(id), "Campagne clôturée : répartition des revenus figée.", ra, "/campagnes/" + id + "/bilan");
    }

    @GetMapping("/{id}/bilan")
    public String bilan(@PathVariable Long id, Model model) {
        model.addAttribute("b", service.bilan(id));
        return "campagnes/bilan";
    }
}
