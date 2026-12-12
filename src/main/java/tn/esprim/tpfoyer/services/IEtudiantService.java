package tn.esprim.tpfoyer.services;

import tn.esprim.tpfoyer.dto.EtudiantRequestDto;
import tn.esprim.tpfoyer.dto.EtudiantResponseDto;
import tn.esprim.tpfoyer.entities.Etudiant;

import java.util.List;

public interface IEtudiantService {

    List<Etudiant> retrieveAllEtudiants();



    void removeEtudiant(Long etudiantId);

    Etudiant modifyEtudiant(Etudiant etudiant);
    EtudiantResponseDto retrieveEtudiant(Long etudiantId);
    EtudiantResponseDto addEtudiant(EtudiantRequestDto dto);
}