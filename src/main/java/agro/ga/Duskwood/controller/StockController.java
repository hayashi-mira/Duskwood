package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/stock")
@RequiredArgsConstructor
public class StockController {
    private final StockService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("stocks", service.lister());
        model.addAttribute("total", service.total());
        return "stock/liste";
    }
}
