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
import tn.iit.stages.dto.EntrepriseRequestDTO;
import tn.iit.stages.dto.EntrepriseResponseDTO;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.mapper.EntrepriseMapper;
import tn.iit.stages.service.EntrepriseService;

@RestController
@RequestMapping("/api/entreprises")
@Tag(name = "Admin")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class EntrepriseApiController {

    private final EntrepriseService entrepriseService;
    private final EntrepriseMapper entrepriseMapper;

    public EntrepriseApiController(EntrepriseService entrepriseService, EntrepriseMapper entrepriseMapper) {
        this.entrepriseService = entrepriseService;
        this.entrepriseMapper = entrepriseMapper;
    }

    @GetMapping
    @Operation(summary = "Lister ou rechercher les entreprises")
    public ResponseEntity<List<EntrepriseResponseDTO>> findAll(
            @RequestParam(required = false) String keyword) {
        List<Entreprise> list = (keyword == null || keyword.isBlank())
                ? entrepriseService.findAll()
                : entrepriseService.search(keyword);
        return ResponseEntity.ok(list.stream().map(entrepriseMapper::toDto).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une entreprise par ID")
    public ResponseEntity<EntrepriseResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(entrepriseMapper.toDto(entrepriseService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Créer une entreprise")
    public ResponseEntity<EntrepriseResponseDTO> create(@Valid @RequestBody EntrepriseRequestDTO request) {
        Entreprise created = entrepriseService.create(entrepriseMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(entrepriseMapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une entreprise")
    public ResponseEntity<EntrepriseResponseDTO> update(
            @PathVariable Long id, @Valid @RequestBody EntrepriseRequestDTO request) {
        Entreprise updated = entrepriseService.update(id, entrepriseMapper.toEntity(request));
        return ResponseEntity.ok(entrepriseMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une entreprise")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        entrepriseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
