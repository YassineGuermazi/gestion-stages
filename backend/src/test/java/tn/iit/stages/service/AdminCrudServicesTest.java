package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.impl.EnseignantServiceImpl;
import tn.iit.stages.service.impl.EntrepriseServiceImpl;
import tn.iit.stages.service.impl.EtudiantServiceImpl;

@ExtendWith(MockitoExtension.class)
class AdminCrudServicesTest {

    @Mock private EtudiantRepository etudiantRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private EntrepriseRepository entrepriseRepository;
    @Mock private StageRepository stageRepository;
    @Mock private UtilisateurRepository utilisateurRepository;

    @InjectMocks private EtudiantServiceImpl etudiantService;
    @InjectMocks private EnseignantServiceImpl enseignantService;
    @InjectMocks private EntrepriseServiceImpl entrepriseService;

    @Test
    void etudiantCreateNormalizesAndRejectsDuplicates() {
        Etudiant input = new Etudiant(" IIT-01 ", " Ben ", " Ali ", " ALI@IIT.TN ", "GL", "3A");
        when(etudiantRepository.existsByMatricule("IIT-01")).thenReturn(false);
        when(etudiantRepository.existsByEmail("ali@iit.tn")).thenReturn(false);
        when(etudiantRepository.save(any(Etudiant.class))).thenAnswer(inv -> inv.getArgument(0));

        Etudiant saved = etudiantService.create(input);
        assertThat(saved.getMatricule()).isEqualTo("IIT-01");
        assertThat(saved.getEmail()).isEqualTo("ali@iit.tn");

        when(etudiantRepository.existsByMatricule("IIT-01")).thenReturn(true);
        assertThatThrownBy(() -> etudiantService.create(input))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void etudiantDeleteBlockedWhenLinkedToActiveStage() {
        Etudiant existing = new Etudiant("IIT-01", "Ben", "Ali", "ali@iit.tn", "GL", "3A");
        existing.setId(1L);
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(stageRepository.existsByEtudiantIdAndStatutIn(1L, StatutStage.ACTIFS)).thenReturn(true);

        assertThatThrownBy(() -> etudiantService.delete(1L))
                .isInstanceOf(BusinessRuleException.class);
        verify(etudiantRepository, never()).delete(any());
    }

    @Test
    void etudiantDeleteSucceedsWhenNoActiveStage() {
        Etudiant existing = new Etudiant("IIT-02", "Khelil", "Sana", "sana@iit.tn", "GL", "3A");
        existing.setId(2L);
        when(etudiantRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(stageRepository.existsByEtudiantIdAndStatutIn(2L, StatutStage.ACTIFS)).thenReturn(false);
        when(utilisateurRepository.findByEtudiantId(2L)).thenReturn(Optional.empty());

        etudiantService.delete(2L);
        verify(etudiantRepository).delete(existing);
    }

    @Test
    void enseignantRejectsDuplicateEmailAndActiveStageDelete() {
        Enseignant ens = new Enseignant("Zayani", "Mohamed", "zayani@iit.tn", "Info", "Spring");
        ens.setId(10L);

        when(enseignantRepository.existsByEmail("zayani@iit.tn")).thenReturn(true);
        assertThatThrownBy(() -> enseignantService.create(ens))
                .isInstanceOf(DuplicateResourceException.class);

        when(enseignantRepository.findById(10L)).thenReturn(Optional.of(ens));
        when(stageRepository.existsByEnseignantIdAndStatutIn(10L, StatutStage.ACTIFS)).thenReturn(true);
        assertThatThrownBy(() -> enseignantService.delete(10L))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void entrepriseCrudValidatesUniquenessAndSearch() {
        Entreprise ent = new Entreprise("SfaxTech", "IT", "Sfax", "contact@sfaxtech.tn", "74000000", "Karim");
        ent.setId(5L);

        when(entrepriseRepository.existsByNomIgnoreCase("SfaxTech")).thenReturn(true);
        assertThatThrownBy(() -> entrepriseService.create(ent))
                .isInstanceOf(DuplicateResourceException.class);

        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> entrepriseService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        when(entrepriseRepository.findByNomContainingIgnoreCaseOrSecteurContainingIgnoreCase(eq("IT"), eq("IT")))
                .thenReturn(List.of(ent));
        assertThat(entrepriseService.search(" IT ")).containsExactly(ent);

        when(entrepriseRepository.findById(5L)).thenReturn(Optional.of(ent));
        when(stageRepository.existsByEntrepriseIdAndStatutIn(5L, StatutStage.ACTIFS)).thenReturn(true);
        assertThatThrownBy(() -> entrepriseService.delete(5L))
                .isInstanceOf(BusinessRuleException.class);
    }
}
