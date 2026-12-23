package tn.iit.stages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.config.OpenApiConfig;
import tn.iit.stages.dto.AvancementEtapeRequestDTO;
import tn.iit.stages.dto.EtapeResponseDTO;
import tn.iit.stages.dto.LivrableRequestDTO;
import tn.iit.stages.dto.LivrableResponseDTO;
import tn.iit.stages.dto.StageResponseDTO;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.mapper.LivrableMapper;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.LivrableService;
import tn.iit.stages.service.StageService;

@RestController
@RequestMapping("/api")
@Tag(name = "Étudiant")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class EtudiantSuiviApiController {

    private final StageService stageService;
    private final EtapeProgressionService etapeProgressionService;
    private final LivrableService livrableService;
    private final StageMapper stageMapper;
    private final LivrableMapper livrableMapper;

    public EtudiantSuiviApiController(
            StageService stageService,
            EtapeProgressionService etapeProgressionService,
            LivrableService livrableService,
            StageMapper stageMapper,
            LivrableMapper livrableMapper) {
        this.stageService = stageService;
        this.etapeProgressionService = etapeProgressionService;
        this.livrableService = livrableService;
        this.stageMapper = stageMapper;
        this.livrableMapper = livrableMapper;
    }

    @GetMapping("/etudiants/{etudiantId}/stage")
    @Operation(summary = "Consulter le stage actif d'un étudiant")
    public ResponseEntity<StageResponseDTO> getMyStage(@PathVariable Long etudiantId) {
        var suivi = stageService.getSuiviCompletByEtudiantId(etudiantId);
        return ResponseEntity.ok(stageMapper.toDto(suivi.stage()));
    }

    @PatchMapping("/etapes/{etapeId}/avancement")
    @Operation(summary = "Déclarer l'avancement d'une étape (PATCH)")
    public ResponseEntity<EtapeResponseDTO> declarerAvancementPatch(
            @PathVariable Long etapeId, @Valid @RequestBody AvancementEtapeRequestDTO request) {
        var updated = etapeProgressionService.declarerAvancement(
                etapeId, request.pourcentageAvancement(), request.description(), request.soumettre());
        return ResponseEntity.ok(toEtapeDto(updated));
    }

    @PutMapping("/etapes/{etapeId}/avancement")
    @Operation(summary = "Déclarer l'avancement d'une étape (PUT)")
    public ResponseEntity<EtapeResponseDTO> declarerAvancementPut(
            @PathVariable Long etapeId, @Valid @RequestBody AvancementEtapeRequestDTO request) {
        var updated = etapeProgressionService.declarerAvancement(
                etapeId, request.pourcentageAvancement(), request.description(), request.soumettre());
        return ResponseEntity.ok(toEtapeDto(updated));
    }

    private EtapeResponseDTO toEtapeDto(EtapeProgression entity) {
        return new EtapeResponseDTO(
                entity.getId(),
                entity.getTitre(),
                entity.getDescription(),
                entity.getOrdre(),
                entity.getPourcentageAvancement(),
                entity.getStatut(),
                entity.getDateEcheance(),
                entity.getDateValidation(),
                entity.getCommentaireValidation(),
                entity.getStage() != null ? entity.getStage().getId() : null);
    }

    @GetMapping("/stages/{stageId}/livrables")
    @Operation(summary = "Lister les livrables d'un stage")
    public ResponseEntity<List<LivrableResponseDTO>> getLivrables(@PathVariable Long stageId) {
        return ResponseEntity.ok(livrableService.findByStageId(stageId).stream()
                .map(livrableMapper::toDto)
                .toList());
    }

    @PostMapping("/stages/{stageId}/livrables")
    @Operation(summary = "Déposer un livrable pour un stage")
    public ResponseEntity<LivrableResponseDTO> deposerLivrable(
            @PathVariable Long stageId, @Valid @RequestBody LivrableRequestDTO request) {
        var created = livrableService.deposer(stageId, livrableMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(livrableMapper.toDto(created));
    }
}
