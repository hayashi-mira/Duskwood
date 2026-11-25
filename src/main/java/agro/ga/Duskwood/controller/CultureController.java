package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.entity.Culture;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.service.CultureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cultures")
@RequiredArgsConstructor
public class CultureController extends BaseController {
    private final CultureService service;

    @GetMapping
    public String liste(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("culture", id == null ? new Culture() : service.trouver(id));
        model.addAttribute("cultures", service.lister());
        return "cultures/liste";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("culture") Culture culture, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.enregistrer(culture);
                ra.addFlashAttribute("succes", "Culture enregistrée.");
                return "redirect:/cultures";
            } catch (RegleGestionException e) {
                br.reject("regle", e.getMessage());
            }
        }
        model.addAttribute("cultures", service.lister());
        return "cultures/liste";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.supprimer(id), "Culture supprimée.", ra, "/cultures");
    }
}
