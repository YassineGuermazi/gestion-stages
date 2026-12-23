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
import tn.iit.stages.dto.EtudiantRequestDTO;
import tn.iit.stages.dto.EtudiantResponseDTO;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.mapper.EtudiantMapper;
import tn.iit.stages.service.EtudiantService;

@RestController
@RequestMapping("/api/etudiants")
@Tag(name = "Admin")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class EtudiantApiController {

    private final EtudiantService etudiantService;
    private final EtudiantMapper etudiantMapper;

    public EtudiantApiController(EtudiantService etudiantService, EtudiantMapper etudiantMapper) {
        this.etudiantService = etudiantService;
        this.etudiantMapper = etudiantMapper;
    }

    @GetMapping
    @Operation(summary = "Lister ou rechercher les étudiants")
    public ResponseEntity<List<EtudiantResponseDTO>> findAll(
            @RequestParam(required = false) String keyword) {
        List<Etudiant> list = (keyword == null || keyword.isBlank())
                ? etudiantService.findAll()
                : etudiantService.search(keyword);
        return ResponseEntity.ok(list.stream().map(etudiantMapper::toDto).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un étudiant par ID")
    public ResponseEntity<EtudiantResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(etudiantMapper.toDto(etudiantService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Créer un étudiant")
    public ResponseEntity<EtudiantResponseDTO> create(@Valid @RequestBody EtudiantRequestDTO request) {
        Etudiant created = etudiantService.create(etudiantMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(etudiantMapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un étudiant")
    public ResponseEntity<EtudiantResponseDTO> update(
            @PathVariable Long id, @Valid @RequestBody EtudiantRequestDTO request) {
        Etudiant updated = etudiantService.update(id, etudiantMapper.toEntity(request));
        return ResponseEntity.ok(etudiantMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un étudiant")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        etudiantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
