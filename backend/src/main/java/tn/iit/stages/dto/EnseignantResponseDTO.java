package tn.iit.stages.dto;

public record EnseignantResponseDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        String departement,
        String specialite
) {
}
