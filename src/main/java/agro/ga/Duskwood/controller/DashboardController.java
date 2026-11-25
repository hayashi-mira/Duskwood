package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/")
    public String accueil(HttpServletRequest request, Model model) {
        if (request.isUserInRole("ADHERENT")) return "redirect:/mon-espace";
        model.addAttribute("s", dashboardService.synthese());
        return "dashboard";
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/403")
    public String interdit() { return "error/403"; }
}
