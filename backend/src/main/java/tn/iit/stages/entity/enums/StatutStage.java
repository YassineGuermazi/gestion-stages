package tn.iit.stages.entity.enums;

import java.util.Set;

public enum StatutStage {
    EN_ATTENTE,
    EN_COURS,
    TERMINE,
    ANNULE;

    public static final Set<StatutStage> ACTIFS = Set.of(EN_ATTENTE, EN_COURS);

    public boolean isActif() {
        return ACTIFS.contains(this);
    }
}
