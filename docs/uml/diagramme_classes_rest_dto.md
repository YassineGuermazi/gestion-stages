# Diagramme de Classes — Couche REST / DTO / Mapper

```mermaid
classDiagram
  class EtudiantApiController {
    +findAll(keyword) List~EtudiantResponseDTO~
    +findById(id) EtudiantResponseDTO
    +create(request) EtudiantResponseDTO
    +update(id, request) EtudiantResponseDTO
    +delete(id) void
  }
  class StageApiController {
    +findAll(statut) List~StageResponseDTO~
    +create(request) StageResponseDTO
    +affecterPatch(id, request) StageResponseDTO
    +affecterPut(id, request) StageResponseDTO
  }
  class AuthApiController {
    +login(request) AuthResponse
    +me(user) UserInfoDTO
  }
  class EtudiantMapper {
    +toDto(Etudiant) EtudiantResponseDTO
    +toEntity(EtudiantRequestDTO) Etudiant
  }
  class StageMapper {
    +toDto(Stage) StageResponseDTO
    +toStatistiquesDto(StatistiquesGlobales) StatistiquesDTO
  }
  class ApiError {
    +Instant timestamp
    +int status
    +String error
    +String message
    +String path
    +Map fieldErrors
  }

  EtudiantApiController --> EtudiantMapper
  StageApiController --> StageMapper
```
