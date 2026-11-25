package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.dto.ParcelleForm;
import agro.ga.Duskwood.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parcelles")
@RequiredArgsConstructor
public class ParcelleController extends BaseController {
    private final ParcelleService service;
    private final AdherentService adherentService;
    private final CultureService cultureService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("parcelles", service.lister());
        return "parcelles/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("parcelle", new ParcelleForm());
        return formulaire(model);
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("parcelle", service.versForm(id));
        return formulaire(model);
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("parcelle") ParcelleForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return formulaire(model);
        service.enregistrer(form);
        ra.addFlashAttribute("succes", "Parcelle enregistrée.");
        return "redirect:/parcelles";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.supprimer(id), "Parcelle supprimée.", ra, "/parcelles");
    }

    private String formulaire(Model model) {
        model.addAttribute("adherents", adherentService.lister());
        model.addAttribute("cultures", cultureService.lister());
        return "parcelles/form";
    }
}
