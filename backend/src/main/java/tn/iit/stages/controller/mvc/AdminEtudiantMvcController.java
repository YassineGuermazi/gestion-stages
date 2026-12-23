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
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.service.EtudiantService;

/**
 * Contrôleur Spring MVC Admin pour le CRUD et la recherche des étudiants ({@code /admin/etudiants}).
 */
@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantMvcController {

    private static final String ACTIVE_PAGE = "admin-etudiants";

    private final EtudiantService etudiantService;

    public AdminEtudiantMvcController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        List<Etudiant> etudiants = (q != null && !q.isBlank())
                ? etudiantService.search(q.trim())
                : etudiantService.findAll();
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("q", q);
        return "admin/etudiants/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("isEdit", false);
        return "admin/etudiants/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("etudiant", etudiantService.findById(id));
        model.addAttribute("isEdit", true);
        return "admin/etudiants/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("etudiant") Etudiant etudiant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", false);
            return "admin/etudiants/form";
        }
        try {
            etudiantService.create(etudiant);
            FlashMessages.addSuccess(redirectAttributes, "Étudiant créé avec succès.");
            return "redirect:/admin/etudiants";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", false);
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            return "admin/etudiants/form";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("etudiant") Etudiant etudiant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        etudiant.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", true);
            return "admin/etudiants/form";
        }
        try {
            etudiantService.update(id, etudiant);
            FlashMessages.addSuccess(redirectAttributes, "Étudiant mis à jour avec succès.");
            return "redirect:/admin/etudiants";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("activePage", ACTIVE_PAGE);
            model.addAttribute("isEdit", true);
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            return "admin/etudiants/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            etudiantService.delete(id);
            FlashMessages.addSuccess(redirectAttributes, "Étudiant supprimé avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/admin/etudiants";
    }
}
