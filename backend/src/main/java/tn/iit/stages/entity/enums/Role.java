package tn.iit.stages.entity.enums;

public enum Role {
    ADMIN,
    ENSEIGNANT,
    ETUDIANT;

    public String getAuthority() {
        return "ROLE_" + name();
    }
}
