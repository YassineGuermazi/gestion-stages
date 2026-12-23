package tn.iit.stages.dto;

public record EtudiantResponseDTO(
        Long id,
        String matricule,
        String nom,
        String prenom,
        String email,
        String filiere,
        String niveau
) {
}
