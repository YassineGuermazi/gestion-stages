package tn.iit.stages.controller.mvc;

import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

/**
 * Contrôleur Spring MVC pour l'espace Enseignant encadrant :
 * sélecteur de profil, liste des étudiants affectés et fiche de suivi complète.
 */
@Controller
@RequestMapping("/enseignant")
public class EnseignantMvcController {

    private static final String ACTIVE_PAGE = "enseignant-etudiants";

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final MvcSecuritySupport securitySupport;

    public EnseignantMvcController(
            EnseignantService enseignantService,
            StageService stageService,
            MvcSecuritySupport securitySupport) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.securitySupport = securitySupport;
    }

    @GetMapping
    public String select(Authentication authentication, Model model) {
        if (!securitySupport.isAdmin(authentication)) {
            Long myId = securitySupport.extractEnseignantId(authentication);
            if (myId != null) {
                return "redirect:/enseignant/" + myId + "/etudiants";
            }
        }
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignants", enseignantService.findAll());
        return "enseignant/select";
    }

    @GetMapping("/{id}/etudiants")
    public String etudiants(@PathVariable Long id, Authentication authentication, Model model) {
        securitySupport.assertEnseignantAccess(authentication, id);
        Enseignant enseignant = enseignantService.findById(id);
        List<Stage> stages = stageService.findByEnseignantId(id);
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignant);
        model.addAttribute("stages", stages);
        return "enseignant/etudiants";
    }

    @GetMapping("/{id}/stages/{stageId}")
    public String stageDetail(
            @PathVariable Long id,
            @PathVariable Long stageId,
            Authentication authentication,
            Model model) {
        securitySupport.assertEnseignantAccess(authentication, id);
        Enseignant enseignant = enseignantService.findById(id);
        StageSuiviComplet suivi = stageService.getSuiviCompletByStageId(stageId);
        if (!securitySupport.isAdmin(authentication)
                && (suivi.stage().getEnseignant() == null
                || !suivi.stage().getEnseignant().getId().equals(id))) {
            throw new AccessDeniedException("Accès refusé : ce stage ne vous est pas affecté.");
        }
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignant);
        model.addAttribute("suivi", suivi);
        model.addAttribute("stage", suivi.stage());
        model.addAttribute("etapes", suivi.etapes());
        model.addAttribute("reunions", suivi.reunions());
        model.addAttribute("observations", suivi.observations());
        model.addAttribute("livrables", suivi.livrables());
        return "enseignant/stage-detail";
    }
}
