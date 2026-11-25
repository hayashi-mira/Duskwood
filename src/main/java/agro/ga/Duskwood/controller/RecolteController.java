package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.dto.RecolteForm;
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
@RequestMapping("/recoltes")
@RequiredArgsConstructor
public class RecolteController extends BaseController {
    private final RecolteService service;
    private final AdherentService adherentService;
    private final CultureService cultureService;
    private final CampagneService campagneService;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "dateLivraison") String tri,
                        @RequestParam(defaultValue = "desc") String dir, Model model) {
        model.addAttribute("page", service.rechercher(q, page, tri, dir));
        model.addAttribute("q", q);
        model.addAttribute("tri", tri);
        model.addAttribute("dir", dir);
        return "recoltes/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        RecolteForm f = new RecolteForm();
        f.setDateLivraison(LocalDate.now());
        model.addAttribute("recolte", f);
        return formulaire(model);
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("recolte", service.versForm(id));
        return formulaire(model);
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("recolte") RecolteForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return formulaire(model);
        try {
            if (form.getId() == null) service.enregistrer(form); else service.modifier(form.getId(), form);
        } catch (RegleGestionException e) {
            br.reject("regle", e.getMessage());
            return formulaire(model);
        }
        ra.addFlashAttribute("succes", "Récolte enregistrée.");
        return "redirect:/recoltes";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        return action(() -> service.supprimer(id), "Récolte supprimée.", ra, "/recoltes");
    }

    private String formulaire(Model model) {
        model.addAttribute("adherents", adherentService.lister());
        model.addAttribute("cultures", cultureService.lister());
        model.addAttribute("campagnes", campagneService.ouvertes());
        return "recoltes/form";
    }
}
