package tn.iit.stages.controller.mvc;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.StageService;

/**
 * Contrôleur Spring MVC Admin pour la gestion CRUD, la recherche et le détail
 * des entreprises d'accueil ({@code /admin/entreprises}).
 */
@Controller
@RequestMapping("/admin/entreprises")
public class AdminEntrepriseMvcController {

    private static final String ACTIVE_PAGE = "admin-entreprises";

    private final EntrepriseService entrepriseService;
    private final StageService stageService;

    public AdminEntrepriseMvcController(EntrepriseService entrepriseService, StageService stageService) {
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        List<Entreprise> entreprises = (q != null && !q.isBlank())
                ? entrepriseService.search(q.trim())
                : entrepriseService.findAll();
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("entreprises", entreprises);
        model.addAttribute("q", q);
        return "admin/entreprises/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Entreprise entreprise = entrepriseService.findById(id);
        List<Stage> stages = stageService.findByEntrepriseId(id);
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("entreprise", entreprise);
        model.addAttribute("stages", stages);
        return "admin/entreprises/detail";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("entreprise", new Entreprise());
        model.addAttribute("isEdit", false);
        return "admin/entreprises/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("entreprise", entrepriseService.findById(id));
        model.addAttribute("isEdit", true);
        return "admin/entreprises/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("entreprise") Entreprise entreprise,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", false);
            return "admin/entreprises/form";
        }
        try {
            entrepriseService.create(entreprise);
            FlashMessages.addSuccess(redirectAttributes, "Entreprise créée avec succès.");
            return "redirect:/admin/entreprises";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", false);
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            return "admin/entreprises/form";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("entreprise") Entreprise entreprise,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        entreprise.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", true);
            return "admin/entreprises/form";
        }
        try {
            entrepriseService.update(id, entreprise);
            FlashMessages.addSuccess(redirectAttributes, "Entreprise mise à jour avec succès.");
            return "redirect:/admin/entreprises";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", true);
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            return "admin/entreprises/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            entrepriseService.delete(id);
            FlashMessages.addSuccess(redirectAttributes, "Entreprise supprimée avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/admin/entreprises";
    }
}
