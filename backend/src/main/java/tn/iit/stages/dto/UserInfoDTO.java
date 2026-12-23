package tn.iit.stages.dto;

import tn.iit.stages.entity.enums.Role;

public record UserInfoDTO(
        Long id,
        String email,
        Role role,
        Long etudiantId,
        Long enseignantId
) {
}
