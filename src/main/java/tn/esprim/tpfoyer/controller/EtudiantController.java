package tn.esprim.tpfoyer.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprim.tpfoyer.dto.EtudiantRequestDto;
import tn.esprim.tpfoyer.dto.EtudiantResponseDto;
import tn.esprim.tpfoyer.entities.Etudiant;
import tn.esprim.tpfoyer.services.IEtudiantService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/etudiant")
public class EtudiantController {

    private final IEtudiantService etudiantService;

    // http://localhost:8089/tpfoyer/etudiant/retrieve-all-etudiants
    @GetMapping("/retrieve-all-etudiants")
    public List<Etudiant> getEtudiants() {
        return etudiantService.retrieveAllEtudiants();
    }



    @GetMapping("/retrieve-etudiant/{etudiant-id}")
    public EtudiantResponseDto retrieveEtudiant(@PathVariable("etudiant-id") Long
                                                        etudiantId) {
        return etudiantService.retrieveEtudiant(etudiantId);
    }
    @PostMapping("/add-etudiant")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponseDto addEtudiant(@Valid @RequestBody EtudiantRequestDto
                                                   dto) {
        return etudiantService.addEtudiant(dto);
    }



    // http://localhost:8089/tpfoyer/etudiant/remove-etudiant/{etudiant-id}
    @DeleteMapping("/remove-etudiant/{etudiant-id}")
    public void removeEtudiant(@PathVariable("etudiant-id") Long eId) {
        etudiantService.removeEtudiant(eId);
    }

    // http://localhost:8089/tpfoyer/etudiant/modify-etudiant
    @PutMapping("/modify-etudiant")
    public Etudiant modifyEtudiant(@RequestBody Etudiant e) {
        return etudiantService.modifyEtudiant(e);
    }
}