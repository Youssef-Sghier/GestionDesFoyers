package tn.esprim.tpfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprim.tpfoyer.entities.Foyer;
import tn.esprim.tpfoyer.entities.Universite;
import tn.esprim.tpfoyer.repository.FoyerRepository;
import tn.esprim.tpfoyer.repository.UniversiteRepository;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class UniversiteServiceImpl implements IUniversiteService {

    private final UniversiteRepository universiteRepository;
    private final FoyerRepository foyerRepository;

    @Override
    public List<Universite> retrieveAllUniversites() {
        return universiteRepository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long universiteId) {
        return universiteRepository.findById(universiteId).get();
    }

    @Override
    public Universite addUniversite(Universite u) {
        return universiteRepository.save(u);
    }

    @Override
    public void removeUniversite(Long universiteId) {
        universiteRepository.deleteById(universiteId);
    }

    @Override
    public Universite modifyUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }

    @Override
    @Transactional
    public Universite affectFoyerAUniversite(Long idFoyer, String nomUniversite) {
        Foyer foyer =foyerRepository.findById(idFoyer).orElseThrow(()-> new EntityNotFoundException("Foyer not found with id " + idFoyer));

        Universite universite = universiteRepository
                .findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "University not found with name " + nomUniversite));
        if(foyer.getUniversite() != null){
            throw new EntityNotFoundException("universite already exists");
        }
        if (universite.getFoyer() != null){
            throw new EntityNotFoundException("universite already exists");
        }
        universite.setFoyer(foyer);
        foyer.setUniversite(universite);
        return universite;
    }
    @Transactional
    public Universite desaffectFoyerAUniversite(Long idFoyer) {

        Foyer foyer = foyerRepository.findById(idFoyer)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Foyer not found with id " + idFoyer));

        Universite universite = foyer.getUniversite();

        if (universite == null) {
            throw new EntityNotFoundException("Aucune universite n'est affectee a ce foyer");
        }

        // Supprimer la relation bidirectionnelle
        foyer.setUniversite(null);
        universite.setFoyer(null);

        return universite;
    }

}