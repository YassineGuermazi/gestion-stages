package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.Enseignant;

public interface EnseignantService {

    List<Enseignant> findAll();

    List<Enseignant> search(String keyword);

    Enseignant findById(Long id);

    Enseignant findByEmail(String email);

    Enseignant create(Enseignant enseignant);

    Enseignant update(Long id, Enseignant enseignant);

    void delete(Long id);
}
