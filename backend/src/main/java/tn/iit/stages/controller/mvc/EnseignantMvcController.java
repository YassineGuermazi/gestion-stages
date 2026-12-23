package tn.iit.stages.controller.mvc;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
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
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.entity.enums.TypeObservation;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.ObservationService;
import tn.iit.stages.service.ReunionSuiviService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

/**
 * Contrôleur Spring MVC pour l'espace Enseignant encadrant :
 * sélecteur de profil, étudiants affectés, fiche de suivi complète et actions
 * pédagogiques (réunions, observations et validation des étapes).
 */
@Controller
@RequestMapping("/enseignant")
public class EnseignantMvcController {

    private static final String ACTIVE_PAGE = "enseignant-etudiants";

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final ReunionSuiviService reunionSuiviService;
    private final ObservationService observationService;
    private final EtapeProgressionService etapeProgressionService;
    private final MvcSecuritySupport securitySupport;

    public EnseignantMvcController(
            EnseignantService enseignantService,
            StageService stageService,
            ReunionSuiviService reunionSuiviService,
            ObservationService observationService,
            EtapeProgressionService etapeProgressionService,
            MvcSecuritySupport securitySupport) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.reunionSuiviService = reunionSuiviService;
        this.observationService = observationService;
        this.etapeProgressionService = etapeProgressionService;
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
        verifyStageAccess(authentication, id, stageId);
        Enseignant enseignant = enseignantService.findById(id);
        StageSuiviComplet suivi = stageService.getSuiviCompletByStageId(stageId);
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignant);
        model.addAttribute("suivi", suivi);
        model.addAttribute("stage", suivi.stage());
        model.addAttribute("etapes", suivi.etapes());
        model.addAttribute("reunions", suivi.reunions());
        model.addAttribute("observations", suivi.observations());
        model.addAttribute("livrables", suivi.livrables());
        model.addAttribute("typesObservation", TypeObservation.values());
        model.addAttribute("statutsReunion", StatutReunion.values());
        model.addAttribute("nextOrdre", suivi.etapes().size() + 1);
        return "enseignant/stage-detail";
    }

    @GetMapping("/{id}/stages/{stageId}/reunions/new")
    public String showNewReunionForm(
            @PathVariable Long id,
            @PathVariable Long stageId,
            Authentication authentication,
            Model model) {
        Stage stage = verifyStageAccess(authentication, id, stageId);
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignantService.findById(id));
        model.addAttribute("stage", stage);
        model.addAttribute("reunion", new ReunionSuivi());
        model.addAttribute("isEdit", false);
        model.addAttribute("statutsReunion", StatutReunion.values());
        return "enseignant/reunion-form";
    }

    @GetMapping("/{id}/stages/{stageId}/reunions/{reunionId}/edit")
    public String showEditReunionForm(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @PathVariable Long reunionId,
            Authentication authentication,
            Model model) {
        Stage stage = verifyStageAccess(authentication, id, stageId);
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignantService.findById(id));
        model.addAttribute("stage", stage);
        model.addAttribute("reunion", reunionSuiviService.findById(reunionId));
        model.addAttribute("isEdit", true);
        model.addAttribute("statutsReunion", StatutReunion.values());
        return "enseignant/reunion-form";
    }

    @PostMapping("/{id}/stages/{stageId}/reunions")
    public String planifierReunion(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @Valid @ModelAttribute("reunion") ReunionSuivi reunion,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        Stage stage = verifyStageAccess(authentication, id, stageId);
        if (bindingResult.hasErrors()) {
            populateReunionForm(model, enseignantService.findById(id), stage, false);
            return "enseignant/reunion-form";
        }
        try {
            reunionSuiviService.planifier(stageId, id, reunion);
            FlashMessages.addSuccess(redirectAttributes, "Réunion de suivi planifiée avec succès.");
            return "redirect:/enseignant/" + id + "/stages/" + stageId;
        } catch (BusinessRuleException ex) {
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            populateReunionForm(model, enseignantService.findById(id), stage, false);
            return "enseignant/reunion-form";
        }
    }

    @PostMapping("/{id}/stages/{stageId}/reunions/{reunionId}")
    public String updateReunion(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @PathVariable Long reunionId,
            @Valid @ModelAttribute("reunion") ReunionSuivi reunion,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        Stage stage = verifyStageAccess(authentication, id, stageId);
        reunion.setId(reunionId);
        if (bindingResult.hasErrors()) {
            populateReunionForm(model, enseignantService.findById(id), stage, true);
            return "enseignant/reunion-form";
        }
        try {
            reunionSuiviService.update(reunionId, reunion);
            FlashMessages.addSuccess(redirectAttributes, "Réunion mise à jour avec succès.");
            return "redirect:/enseignant/" + id + "/stages/" + stageId;
        } catch (BusinessRuleException ex) {
            model.addAttribute(FlashMessages.ERROR, ex.getMessage());
            populateReunionForm(model, enseignantService.findById(id), stage, true);
            return "enseignant/reunion-form";
        }
    }

    @PostMapping("/{id}/stages/{stageId}/reunions/{reunionId}/cloturer")
    public String cloturerReunion(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @PathVariable Long reunionId,
            @RequestParam(name = "statut", defaultValue = "REALISEE") StatutReunion statut,
            @RequestParam(name = "compteRendu", required = false) String compteRendu,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        verifyStageAccess(authentication, id, stageId);
        try {
            reunionSuiviService.changerStatut(reunionId, statut, compteRendu);
            FlashMessages.addSuccess(redirectAttributes, "Compte-rendu et statut de la réunion enregistrés.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/enseignant/" + id + "/stages/" + stageId;
    }

    @PostMapping("/{id}/stages/{stageId}/observations")
    public String ajouterObservation(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @RequestParam("type") TypeObservation type,
            @RequestParam("contenu") String contenu,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        verifyStageAccess(authentication, id, stageId);
        if (contenu == null || contenu.isBlank()) {
            FlashMessages.addError(redirectAttributes, "Le contenu de l'observation est obligatoire.");
            return "redirect:/enseignant/" + id + "/stages/" + stageId;
        }
        Observation observation = new Observation();
        observation.setType(type);
        observation.setContenu(contenu.trim());
        try {
            observationService.ajouter(stageId, id, observation);
            FlashMessages.addSuccess(redirectAttributes, "Observation ajoutée avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/enseignant/" + id + "/stages/" + stageId;
    }

    @PostMapping("/{id}/stages/{stageId}/etapes")
    public String ajouterEtape(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @RequestParam("titre") String titre,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam("ordre") Integer ordre,
            @RequestParam(name = "dateEcheance", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEcheance,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        verifyStageAccess(authentication, id, stageId);
        if (titre == null || titre.isBlank()) {
            FlashMessages.addError(redirectAttributes, "Le titre de l'étape est obligatoire.");
            return "redirect:/enseignant/" + id + "/stages/" + stageId;
        }
        EtapeProgression etape = new EtapeProgression();
        etape.setTitre(titre.trim());
        etape.setDescription(description);
        etape.setOrdre(ordre);
        etape.setDateEcheance(dateEcheance);
        try {
            etapeProgressionService.creer(stageId, etape);
            FlashMessages.addSuccess(redirectAttributes, "Nouvelle étape ajoutée avec succès.");
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/enseignant/" + id + "/stages/" + stageId;
    }

    @PostMapping("/{id}/stages/{stageId}/etapes/{etapeId}/valider")
    public String validerOuRefuserEtape(
            @PathVariable Long id,
            @PathVariable Long stageId,
            @PathVariable Long etapeId,
            @RequestParam("validee") boolean validee,
            @RequestParam(name = "commentaire", required = false) String commentaire,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        verifyStageAccess(authentication, id, stageId);
        try {
            etapeProgressionService.validerOuRefuser(etapeId, validee, id, commentaire);
            String msg = validee
                    ? "Étape validée avec succès. Progression recalculée."
                    : "Étape renvoyée à correction avec succès.";
            FlashMessages.addSuccess(redirectAttributes, msg);
        } catch (BusinessRuleException ex) {
            FlashMessages.addError(redirectAttributes, ex.getMessage());
        }
        return "redirect:/enseignant/" + id + "/stages/" + stageId;
    }

    private Stage verifyStageAccess(Authentication authentication, Long enseignantId, Long stageId) {
        securitySupport.assertEnseignantAccess(authentication, enseignantId);
        Stage stage = stageService.findById(stageId);
        if (!securitySupport.isAdmin(authentication)
                && (stage.getEnseignant() == null
                || !stage.getEnseignant().getId().equals(enseignantId))) {
            throw new AccessDeniedException("Accès refusé : ce stage ne vous est pas affecté.");
        }
        return stage;
    }

    private void populateReunionForm(Model model, Enseignant enseignant, Stage stage, boolean isEdit) {
        model.addAttribute("activePage", ACTIVE_PAGE);
        model.addAttribute("enseignant", enseignant);
        model.addAttribute("stage", stage);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("statutsReunion", StatutReunion.values());
    }
}
