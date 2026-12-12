package tn.esprim.tpfoyer.services;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprim.tpfoyer.entities.Foyer;
import tn.esprim.tpfoyer.entities.Universite;
import tn.esprim.tpfoyer.repository.FoyerRepository;
import tn.esprim.tpfoyer.repository.UniversiteRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class FoyerServiceImpl implements IFoyerService {

    private final FoyerRepository foyerRepository;
    private final UniversiteRepository universiteRepository;

    @Override
    public List<Foyer> retrieveAllFoyers() {
        return foyerRepository.findAll();
    }

    @Override
    public Foyer retrieveFoyer(Long foyerId) {
        return foyerRepository.findById(foyerId).get();
    }

    @Override
    public Foyer addFoyer(Foyer f) {
        return foyerRepository.save(f);
    }

    @Override
    public void removeFoyer(Long foyerId) {
        foyerRepository.deleteById(foyerId);
    }

    @Override
    public Foyer modifyFoyer(Foyer foyer) {
        return foyerRepository.save(foyer);
    }

    @Override
    @Transactional
    public Foyer ajouterFoyerEtAffecterAuniversite(Foyer f, Long idUniversite) {
        Universite universite = universiteRepository.findById(idUniversite).orElseThrow(() -> new RuntimeException(" l'universite est introuvable"));

        if (universite.getFoyer() != null) {
            throw new IllegalStateException("L'universite est deja associe");
        }

        if (f.getBlocs() != null) {

            f.getBlocs().forEach(bloc -> bloc.setFoyer(f));
        }

        Foyer savedfoyer = foyerRepository.save(f);
        universite.setFoyer(savedfoyer);



        return savedfoyer;
    }


}