package tn.iit.stages.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

/**
 * Contrôleur Spring MVC pour l'espace Étudiant stagiaire :
 * sélecteur de profil (Admin) et fiche complète du stage avec suivi & observations.
 */
@Controller
@RequestMapping("/etudiant")
public class EtudiantMvcController {

    private static final String ACTIVE_PAGE = "etudiant-stage";

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final MvcSecuritySupport securitySupport;

    public EtudiantMvcController(
            EtudiantService etudiantService,
            StageService stageService,
            MvcSecuritySupport securitySupport) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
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
        } catch (ResourceNotFoundException ex) {
            model.addAttribute("hasStage", false);
            model.addAttribute("stage", null);
        }
        return "etudiant/stage";
    }
}
