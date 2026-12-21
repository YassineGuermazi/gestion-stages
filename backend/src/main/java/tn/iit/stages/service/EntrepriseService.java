package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.Entreprise;

public interface EntrepriseService {

    List<Entreprise> findAll();

    List<Entreprise> search(String keyword);

    Entreprise findById(Long id);

    Entreprise create(Entreprise entreprise);

    Entreprise update(Long id, Entreprise entreprise);

    void delete(Long id);
}
