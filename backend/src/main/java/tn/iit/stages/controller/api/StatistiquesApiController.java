package tn.iit.stages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.config.OpenApiConfig;
import tn.iit.stages.dto.StatistiquesDTO;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.StatistiquesService;

@RestController
@RequestMapping("/api/statistiques")
@Tag(name = "Admin")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class StatistiquesApiController {

    private final StatistiquesService statistiquesService;
    private final StageMapper stageMapper;

    public StatistiquesApiController(StatistiquesService statistiquesService, StageMapper stageMapper) {
        this.statistiquesService = statistiquesService;
        this.stageMapper = stageMapper;
    }

    @GetMapping
    @Operation(summary = "Obtenir les statistiques globales des stages")
    public ResponseEntity<StatistiquesDTO> getStatistiques() {
        return ResponseEntity.ok(stageMapper.toStatistiquesDto(statistiquesService.getStatistiquesGlobales()));
    }
}
