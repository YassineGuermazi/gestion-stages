package tn.iit.stages.dto;

public record EntrepriseResponseDTO(
        Long id,
        String nom,
        String secteur,
        String adresse,
        String emailContact,
        String telephone,
        String tuteurEntreprise
) {
}
