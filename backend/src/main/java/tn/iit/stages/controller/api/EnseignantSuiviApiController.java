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
import tn.iit.stages.dto.EtapeResponseDTO;
import tn.iit.stages.dto.ObservationRequestDTO;
import tn.iit.stages.dto.ObservationResponseDTO;
import tn.iit.stages.dto.ReunionRequestDTO;
import tn.iit.stages.dto.ReunionResponseDTO;
import tn.iit.stages.dto.StageResponseDTO;
import tn.iit.stages.dto.ValidationEtapeRequestDTO;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.mapper.SuiviMapper;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.ObservationService;
import tn.iit.stages.service.ReunionSuiviService;
import tn.iit.stages.service.StageService;

@RestController
@RequestMapping("/api")
@Tag(name = "Enseignant")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class EnseignantSuiviApiController {

    private final StageService stageService;
    private final ReunionSuiviService reunionSuiviService;
    private final ObservationService observationService;
    private final EtapeProgressionService etapeProgressionService;
    private final StageMapper stageMapper;
    private final SuiviMapper suiviMapper;

    public EnseignantSuiviApiController(
            StageService stageService,
            ReunionSuiviService reunionSuiviService,
            ObservationService observationService,
            EtapeProgressionService etapeProgressionService,
            StageMapper stageMapper,
            SuiviMapper suiviMapper) {
        this.stageService = stageService;
        this.reunionSuiviService = reunionSuiviService;
        this.observationService = observationService;
        this.etapeProgressionService = etapeProgressionService;
        this.stageMapper = stageMapper;
        this.suiviMapper = suiviMapper;
    }

    @GetMapping("/enseignants/{enseignantId}/stages")
    @Operation(summary = "Lister les stages encadrés par un enseignant")
    public ResponseEntity<List<StageResponseDTO>> getStagesByEnseignant(@PathVariable Long enseignantId) {
        return ResponseEntity.ok(stageService.findByEnseignantId(enseignantId).stream()
                .map(stageMapper::toDto)
                .toList());
    }

    @GetMapping("/stages/{stageId}/reunions")
    @Operation(summary = "Lister les réunions de suivi d'un stage")
    public ResponseEntity<List<ReunionResponseDTO>> getReunions(@PathVariable Long stageId) {
        return ResponseEntity.ok(reunionSuiviService.findByStageId(stageId).stream()
                .map(suiviMapper::toDto)
                .toList());
    }

    @PostMapping("/stages/{stageId}/reunions")
    @Operation(summary = "Planifier une réunion de suivi")
    public ResponseEntity<ReunionResponseDTO> planifierReunion(
            @PathVariable Long stageId, @Valid @RequestBody ReunionRequestDTO request) {
        var created = reunionSuiviService.planifier(
                stageId, request.enseignantId(), suiviMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(suiviMapper.toDto(created));
    }

    @GetMapping("/stages/{stageId}/observations")
    @Operation(summary = "Lister les observations d'un stage")
    public ResponseEntity<List<ObservationResponseDTO>> getObservations(@PathVariable Long stageId) {
        return ResponseEntity.ok(observationService.findByStageId(stageId).stream()
                .map(suiviMapper::toDto)
                .toList());
    }

    @PostMapping("/stages/{stageId}/observations")
    @Operation(summary = "Ajouter une observation ou recommandation")
    public ResponseEntity<ObservationResponseDTO> ajouterObservation(
            @PathVariable Long stageId, @Valid @RequestBody ObservationRequestDTO request) {
        var created = observationService.ajouter(
                stageId, request.enseignantId(), suiviMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(suiviMapper.toDto(created));
    }

    @PatchMapping("/etapes/{etapeId}/valider")
    @Operation(summary = "Valider ou refuser une étape de progression (PATCH)")
    public ResponseEntity<EtapeResponseDTO> validerEtapePatch(
            @PathVariable Long etapeId, @Valid @RequestBody ValidationEtapeRequestDTO request) {
        var updated = etapeProgressionService.validerOuRefuser(
                etapeId, request.validee(), request.enseignantId(), request.commentaire());
        return ResponseEntity.ok(suiviMapper.toDto(updated));
    }

    @PutMapping("/etapes/{etapeId}/valider")
    @Operation(summary = "Valider ou refuser une étape de progression (PUT)")
    public ResponseEntity<EtapeResponseDTO> validerEtapePut(
            @PathVariable Long etapeId, @Valid @RequestBody ValidationEtapeRequestDTO request) {
        var updated = etapeProgressionService.validerOuRefuser(
                etapeId, request.validee(), request.enseignantId(), request.commentaire());
        return ResponseEntity.ok(suiviMapper.toDto(updated));
    }
}
