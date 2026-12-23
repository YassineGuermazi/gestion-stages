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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.config.OpenApiConfig;
import tn.iit.stages.dto.EnseignantRequestDTO;
import tn.iit.stages.dto.EnseignantResponseDTO;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.mapper.EnseignantMapper;
import tn.iit.stages.service.EnseignantService;

@RestController
@RequestMapping("/api/enseignants")
@Tag(name = "Admin")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class EnseignantApiController {

    private final EnseignantService enseignantService;
    private final EnseignantMapper enseignantMapper;

    public EnseignantApiController(EnseignantService enseignantService, EnseignantMapper enseignantMapper) {
        this.enseignantService = enseignantService;
        this.enseignantMapper = enseignantMapper;
    }

    @GetMapping
    @Operation(summary = "Lister ou rechercher les enseignants")
    public ResponseEntity<List<EnseignantResponseDTO>> findAll(
            @RequestParam(required = false) String keyword) {
        List<Enseignant> list = (keyword == null || keyword.isBlank())
                ? enseignantService.findAll()
                : enseignantService.search(keyword);
        return ResponseEntity.ok(list.stream().map(enseignantMapper::toDto).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un enseignant par ID")
    public ResponseEntity<EnseignantResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(enseignantMapper.toDto(enseignantService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Créer un enseignant")
    public ResponseEntity<EnseignantResponseDTO> create(@Valid @RequestBody EnseignantRequestDTO request) {
        Enseignant created = enseignantService.create(enseignantMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(enseignantMapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un enseignant")
    public ResponseEntity<EnseignantResponseDTO> update(
            @PathVariable Long id, @Valid @RequestBody EnseignantRequestDTO request) {
        Enseignant updated = enseignantService.update(id, enseignantMapper.toEntity(request));
        return ResponseEntity.ok(enseignantMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un enseignant")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        enseignantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
