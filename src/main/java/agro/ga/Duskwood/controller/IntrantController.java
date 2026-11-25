package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.dto.DistributionForm;
import agro.ga.Duskwood.entity.Intrant;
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
@RequestMapping("/intrants")
@RequiredArgsConstructor
public class IntrantController extends BaseController {
    private final IntrantService service;
    private final AdherentService adherentService;
    private final CampagneService campagneService;

    @GetMapping
    public String liste(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("intrant", id == null ? new Intrant() : service.trouver(id));
        model.addAttribute("intrants", service.lister());
        return "intrants/liste";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("intrant") Intrant intrant, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("intrants", service.lister());
            return "intrants/liste";
        }
        service.enregistrer(intrant);
        ra.addFlashAttribute("succes", "Intrant enregistré.");
        return "redirect:/intrants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.supprimer(id), "Intrant supprimé.", ra, "/intrants");
    }

    @GetMapping("/distributions")
    public String distributions(Model model) {
        DistributionForm f = new DistributionForm();
        f.setDateDistribution(LocalDate.now());
        model.addAttribute("distribution", f);
        return listeDistributions(model);
    }

    @PostMapping("/distributions")
    public String distribuer(@Valid @ModelAttribute("distribution") DistributionForm form, BindingResult br,
                             Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.distribuer(form);
                ra.addFlashAttribute("succes", "Distribution enregistrée (crédit ajouté).");
                return "redirect:/intrants/distributions";
            } catch (RegleGestionException e) {
                br.reject("regle", e.getMessage());
            }
        }
        return listeDistributions(model);
    }

    @PostMapping("/distributions/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.annulerDistribution(id), "Distribution annulée.", ra, "/intrants/distributions");
    }

    private String listeDistributions(Model model) {
        model.addAttribute("distributions", service.distributions());
        model.addAttribute("intrants", service.lister());
        model.addAttribute("adherents", adherentService.lister());
        model.addAttribute("campagnes", campagneService.ouvertes());
        return "intrants/distributions";
    }
}
