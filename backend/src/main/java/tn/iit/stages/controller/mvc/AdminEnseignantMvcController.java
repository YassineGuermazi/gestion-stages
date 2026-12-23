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
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.service.EnseignantService;

/**
 * Contrôleur Spring MVC Admin pour le CRUD et la recherche des enseignants ({@code /admin/enseignants}).
 */
@Controller
@RequestMapping("/admin/enseignants")
public class AdminEnseignantMvcController {

    private static final String ACTIVE_PAGE = "admin-enseignants";

    private final EnseignantService enseignantService;

    public AdminEnseignantMvcController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        List<Enseignant> enseignants = (q != null && !q.isBlank())
                ? enseignantService.search(q.trim())
                : enseignantService.findAll();
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignants", enseignants);
        model.addAttribute("q", q);
        return "admin/enseignants/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", new Enseignant());
        model.addAttribute("isEdit", false);
        return "admin/enseignants/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignantService.findById(id));
        model.addAttribute("isEdit", true);
        return "admin/enseignants/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("enseignant") Enseignant enseignant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", false);
            return "admin/enseignants/form";
        }
        try {
            enseignantService.create(enseignant);
            FlashMessages.addSuccess(redirectAttributes, "Enseignant créé avec succès.");
            return "redirect:/admin/enseignants";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", false);
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            return "admin/enseignants/form";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("enseignant") Enseignant enseignant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        enseignant.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", true);
            return "admin/enseignants/form";
        }
        try {
            enseignantService.update(id, enseignant);
            FlashMessages.addSuccess(redirectAttributes, "Enseignant mis à jour avec succès.");
            return "redirect:/admin/enseignants";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", true);
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            return "admin/enseignants/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            enseignantService.delete(id);
            FlashMessages.addSuccess(redirectAttributes, "Enseignant supprimé avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/admin/enseignants";
    }
}
