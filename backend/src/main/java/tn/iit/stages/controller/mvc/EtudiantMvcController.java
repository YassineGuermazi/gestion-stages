package tn.iit.stages.controller.mvc;

import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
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
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.TypeLivrable;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.LivrableService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

/**
 * Contrôleur Spring MVC pour l'espace Étudiant stagiaire :
 * sélecteur de profil (Admin), fiche complète du stage, déclaration d'avancement
 * et dépôt/suppression des livrables.
 */
@Controller
@RequestMapping("/etudiant")
public class EtudiantMvcController {

    private static final String ACTIVE_PAGE = "etudiant-stage";

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final EtapeProgressionService etapeProgressionService;
    private final LivrableService livrableService;
    private final MvcSecuritySupport securitySupport;

    public EtudiantMvcController(
            EtudiantService etudiantService,
            StageService stageService,
            EtapeProgressionService etapeProgressionService,
            LivrableService livrableService,
            MvcSecuritySupport securitySupport) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.etapeProgressionService = etapeProgressionService;
        this.livrableService = livrableService;
        this.securitySupport = securitySupport;
    }

    @GetMapping
    public String select(Authentication authentication, Model model) {
        if (!securitySupport.isAdmin(authentication)) {
            Long myId = securitySupport.extractEtudiantId(authentication);
            if (myId != null) {
                return "redirect:/etudiant/" + myId + "/stage";
            }
        }
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("etudiants", etudiantService.findAll());
        return "etudiant/select";
    }

    @GetMapping("/{id}/stage")
    public String stage(@PathVariable Long id, Authentication authentication, Model model) {
        securitySupport.assertEtudiantAccess(authentication, id);
        Etudiant etudiant = etudiantService.findById(id);
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("etudiant", etudiant);
        try {
            StageSuiviComplet suivi = stageService.getSuiviCompletByEtudiantId(id);
            model.addAttribute("hasStage", true);
            model.addAttribute("suivi", suivi);
            model.addAttribute("stage", suivi.stage());
            model.addAttribute("etapes", suivi.etapes());
            model.addAttribute("reunions", suivi.reunions());
            model.addAttribute("observations", suivi.observations());
            model.addAttribute("livrables", suivi.livrables());
            model.addAttribute("typesLivrable", TypeLivrable.values());
            model.addAttribute("livrableForm", new Livrable());
        } catch (ResourceNotFoundException ex) {
            model.addAttribute("hasStage", false);
            model.addAttribute("stage", null);
        }
        return "etudiant/stage";
    }

    @PostMapping("/{id}/etapes/{etapeId}/avancement")
    public String declarerAvancement(
            @PathVariable Long id,
            @PathVariable Long etapeId,
            @RequestParam(name = "pourcentageAvancement", required = false) Integer pourcentageAvancement,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "soumettre", defaultValue = "false") boolean soumettre,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        securitySupport.assertEtudiantAccess(authentication, id);
        boolean belongsToStudent = stageService.getSuiviCompletByEtudiantId(id).etapes().stream()
                .anyMatch(e -> e.getId().equals(etapeId));
        if (!belongsToStudent) {
            throw new AccessDeniedException("Accès refusé : cette étape n'appartient pas à votre stage.");
        }
        if (pourcentageAvancement == null || pourcentageAvancement < 0 || pourcentageAvancement > 100) {
            FlashMessages.addError(
                    redirectAttributes, "Le pourcentage d'avancement doit être compris entre 0 et 100.");
            return "redirect:/etudiant/" + id + "/stage";
        }
        try {
            etapeProgressionService.declarerAvancement(etapeId, pourcentageAvancement, description, soumettre);
            String message = soumettre
                    ? "Avancement déclaré et étape soumise pour validation."
                    : "Avancement mis à jour avec succès.";
            FlashMessages.addSuccess(redirectAttributes, message);
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/etudiant/" + id + "/stage";
    }

    @PostMapping("/{id}/stages/{stageId}/livrables")
    public String deposerLivrable(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @Valid @ModelAttribute("livrableForm") Livrable livrable,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        verifyStageOwnedByStudent(authentication, id, stageId);
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .findFirst()
                    .map(err -> err.getDefaultMessage())
                    .orElse("Veuillez renseigner un titre et une URL/référence valides pour le livrable.");
            FlashMessages.addError(redirectAttributes, message);
            return "redirect:/etudiant/" + id + "/stage";
        }
        try {
            livrableService.deposer(stageId, livrable);
            FlashMessages.addSuccess(redirectAttributes, "Livrable déposé avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/etudiant/" + id + "/stage";
    }

    @PostMapping("/{id}/stages/{stageId}/livrables/{livrableId}/delete")
    public String supprimerLivrable(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @PathVariable Long livrableId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        verifyStageOwnedByStudent(authentication, id, stageId);
        boolean belongsToStage = stageService.getSuiviCompletByStageId(stageId).livrables().stream()
                .anyMatch(l -> l.getId().equals(livrableId));
        if (!belongsToStage) {
            throw new AccessDeniedException("Accès refusé : ce livrable n'appartient pas à votre stage.");
        }
        try {
            livrableService.delete(livrableId);
            FlashMessages.addSuccess(redirectAttributes, "Livrable supprimé avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/etudiant/" + id + "/stage";
    }

    private void verifyStageOwnedByStudent(Authentication authentication, Long etudiantId, Long stageId) {
        securitySupport.assertEtudiantAccess(authentication, etudiantId);
        Stage stage = stageService.findById(stageId);
        if (!securitySupport.isAdmin(authentication)
                && !stage.getEtudiant().getId().equals(etudiantId)) {
            throw new AccessDeniedException("Accès refusé : ce stage ne vous appartient pas.");
        }
    }
}
