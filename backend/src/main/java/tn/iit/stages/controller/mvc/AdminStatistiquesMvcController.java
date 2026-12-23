package tn.iit.stages.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.stages.service.StatistiquesService;
import tn.iit.stages.service.model.StatistiquesGlobales;

/**
 * Contrôleur Spring MVC Admin pour le tableau de bord des statistiques globales
 * ({@code /admin/statistiques}).
 */
@Controller
@RequestMapping("/admin/statistiques")
public class AdminStatistiquesMvcController {

    private final StatistiquesService statistiquesService;

    public AdminStatistiquesMvcController(StatistiquesService statistiquesService) {
        this.statistiquesService = statistiquesService;
    }

    @GetMapping
    public String dashboard(Model model) {
        StatistiquesGlobales stats = statistiquesService.getStatistiquesGlobales();
        model.addAttribute("activePage", "admin-statistiques");
        model.addAttribute("stats", stats);
        return "admin/statistiques";
    }
}
