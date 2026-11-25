package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.dto.VenteForm;
import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/ventes")
@RequiredArgsConstructor
public class VenteController extends BaseController {
    private final VenteService service;
    private final CultureService cultureService;
    private final CampagneService campagneService;

    @GetMapping
    public String liste(Model model) {
        VenteForm f = new VenteForm();
        f.setDateVente(LocalDate.now());
        model.addAttribute("vente", f);
        return page(model);
    }

    @PostMapping
    public String vendre(@Valid @ModelAttribute("vente") VenteForm form, BindingResult br,
                         Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.vendre(form);
                ra.addFlashAttribute("succes", "Vente enregistrée.");
                return "redirect:/ventes";
            } catch (RegleGestionException e) {
                br.reject("regle", e.getMessage());
            }
        }
        return page(model);
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.annuler(id), "Vente annulée, stock restitué.", ra, "/ventes");
    }

    private String page(Model model) {
        model.addAttribute("ventes", service.lister());
        model.addAttribute("cultures", cultureService.lister());
        model.addAttribute("campagnes", campagneService.ouvertes());
        return "ventes/liste";
    }
}
