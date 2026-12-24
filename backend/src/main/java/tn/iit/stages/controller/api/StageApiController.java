package tn.iit.stages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.config.OpenApiConfig;
import tn.iit.stages.dto.AffectationRequestDTO;
import tn.iit.stages.dto.StageRequestDTO;
import tn.iit.stages.dto.StageResponseDTO;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.StageService;

@RestController
@RequestMapping("/api/stages")
@Tag(name = "Admin")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class StageApiController {

    private final StageService stageService;
    private final StageMapper stageMapper;

    public StageApiController(StageService stageService, StageMapper stageMapper) {
        this.stageService = stageService;
        this.stageMapper = stageMapper;
    }

    @GetMapping
    @Operation(summary = "Lister les stages (optionnellement filtrés par statut)")
    public ResponseEntity<List<StageResponseDTO>> findAll(
            @RequestParam(required = false) StatutStage statut) {
        List<Stage> list = statut != null
                ? stageService.findByStatut(statut)
                : stageService.findAll();
        return ResponseEntity.ok(list.stream().map(stageMapper::toDto).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un stage par ID")
    public ResponseEntity<StageResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(stageMapper.toDto(stageService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Créer un stage")
    public ResponseEntity<StageResponseDTO> create(@Valid @RequestBody StageRequestDTO request) {
        Stage created = stageService.create(
                stageMapper.toEntity(request),
                request.etudiantId(),
                request.entrepriseId(),
                request.enseignantId(),
                request.genererEtapesInitiales());
        return ResponseEntity.status(HttpStatus.CREATED).body(stageMapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un stage")
    public ResponseEntity<StageResponseDTO> update(
            @PathVariable Long id, @Valid @RequestBody StageRequestDTO request) {
        Stage updated = stageService.update(id, stageMapper.toEntity(request));
        return ResponseEntity.ok(stageMapper.toDto(updated));
    }

    @PatchMapping("/{id}/affecter")
    @Operation(summary = "Affecter un enseignant encadrant à un stage (PATCH)")
    public ResponseEntity<StageResponseDTO> affecterPatch(
            @PathVariable Long id, @Valid @RequestBody AffectationRequestDTO request) {
        return ResponseEntity.ok(stageMapper.toDto(
                stageService.affecterEnseignant(id, request.enseignantId())));
    }

    @PutMapping("/{id}/affecter")
    @Operation(summary = "Affecter un enseignant encadrant à un stage (PUT)")
    public ResponseEntity<StageResponseDTO> affecterPut(
            @PathVariable Long id, @Valid @RequestBody AffectationRequestDTO request) {
        return ResponseEntity.ok(stageMapper.toDto(
                stageService.affecterEnseignant(id, request.enseignantId())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un stage")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
