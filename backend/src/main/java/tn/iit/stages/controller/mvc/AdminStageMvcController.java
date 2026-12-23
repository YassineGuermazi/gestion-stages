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
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;

/**
 * Contrôleur Spring MVC Admin pour la gestion des stages et l'affectation
 * des enseignants encadrants ({@code /admin/stages}).
 */
@Controller
@RequestMapping("/admin/stages")
public class AdminStageMvcController {

    private static final String ACTIVE_PAGE = "admin-stages";

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;

    public AdminStageMvcController(
            StageService stageService,
            EtudiantService etudiantService,
            EnseignantService enseignantService,
            EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String list(@RequestParam(name = "statut", required = false) StatutStage statut, Model model) {
        List<Stage> stages = (statut != null)
                ? stageService.findByStatut(statut)
                : stageService.findAll();
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("stages", stages);
        model.addAttribute("selectedStatut", statut);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("enseignants", enseignantService.findAll());
        return "admin/stages/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        populateFormModel(model, new Stage(), false, null, null, null);
        return "admin/stages/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Stage stage = stageService.findById(id);
        Long enseignantId = stage.getEnseignant() != null ? stage.getEnseignant().getId() : null;
        populateFormModel(
                model,
                stage,
                true,
                stage.getEtudiant().getId(),
                stage.getEntreprise().getId(),
                enseignantId);
        return "admin/stages/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("stage") Stage stage,
            BindingResult bindingResult,
            @RequestParam(name = "etudiantId", required = false) Long etudiantId,
            @RequestParam(name = "entrepriseId", required = false) Long entrepriseId,
            @RequestParam(name = "enseignantId", required = false) Long enseignantId,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors() || etudiantId == null || entrepriseId == null) {
            if (etudiantId == null || entrepriseId == null) {
                model.addAttribute(FlashMessages.ERROR, "Veuillez sélectionner un étudiant et une entreprise.");
            }
            populateFormModel(model, stage, false, etudiantId, entrepriseId, enseignantId);
            return "admin/stages/form";
        }
        try {
            stageService.create(stage, etudiantId, entrepriseId, enseignantId, true);
            FlashMessages.addSuccess(redirectAttributes, "Stage créé avec succès (étapes initiales générées).");
            return "redirect:/admin/stages";
        } catch (BusinessRuleException | DuplicateResourceException | ResourceNotFoundException ex) {
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            populateFormModel(model, stage, false, etudiantId, entrepriseId, enseignantId);
            return "admin/stages/form";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("stage") Stage stage,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        stage.setId(id);
        if (bindingResult.hasErrors()) {
            Stage existing = stageService.findById(id);
            stage.setEtudiant(existing.getEtudiant());
            stage.setEntreprise(existing.getEntreprise());
            stage.setEnseignant(existing.getEnseignant());
            populateFormModel(
                    model,
                    stage,
                    true,
                    existing.getEtudiant().getId(),
                    existing.getEntreprise().getId(),
                    existing.getEnseignant() != null ? existing.getEnseignant().getId() : null);
            return "admin/stages/form";
        }
        try {
            stageService.update(id, stage);
            FlashMessages.addSuccess(redirectAttributes, "Stage mis à jour avec succès.");
            return "redirect:/admin/stages";
        } catch (BusinessRuleException | DuplicateResourceException ex) {
            Stage existing = stageService.findById(id);
            stage.setEtudiant(existing.getEtudiant());
            stage.setEntreprise(existing.getEntreprise());
            stage.setEnseignant(existing.getEnseignant());
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            populateFormModel(
                    model,
                    stage,
                    true,
                    existing.getEtudiant().getId(),
                    existing.getEntreprise().getId(),
                    existing.getEnseignant() != null ? existing.getEnseignant().getId() : null);
            return "admin/stages/form";
        }
    }

    @PostMapping("/{id}/affecter")
    public String affecterEnseignant(
            @PathVariable Long id,
            @RequestParam("enseignantId") Long enseignantId,
            RedirectAttributes redirectAttributes) {
        try {
            stageService.affecterEnseignant(id, enseignantId);
            FlashMessages.addSuccess(redirectAttributes, "Enseignant encadrant affecté avec succès.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(
            @PathVariable Long id,
            @RequestParam("statut") StatutStage statut,
            RedirectAttributes redirectAttributes) {
        try {
            stageService.changerStatut(id, statut);
            FlashMessages.addSuccess(redirectAttributes, "Statut du stage mis à jour.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            stageService.delete(id);
            FlashMessages.addSuccess(redirectAttributes, "Stage supprimé avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/admin/stages";
    }

    private void populateFormModel(
            Model model,
            Stage stage,
            boolean isEdit,
            Long selectedEtudiantId,
            Long selectedEntrepriseId,
            Long selectedEnseignantId) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("stage", stage);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("entreprises", entrepriseService.findAll());
        model.addAttribute("enseignants", enseignantService.findAll());
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("selectedEtudiantId", selectedEtudiantId);
        model.addAttribute("selectedEntrepriseId", selectedEntrepriseId);
        model.addAttribute("selectedEnseignantId", selectedEnseignantId);
    }
}
