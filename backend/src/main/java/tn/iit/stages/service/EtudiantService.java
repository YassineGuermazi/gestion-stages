package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.Etudiant;

public interface EtudiantService {

    List<Etudiant> findAll();

    List<Etudiant> search(String keyword);

    Etudiant findById(Long id);

    Etudiant findByEmail(String email);

    Etudiant create(Etudiant etudiant);

    Etudiant update(Long id, Etudiant etudiant);

    void delete(Long id);
}
