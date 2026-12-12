package tn.esprim.tpfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprim.tpfoyer.entities.Bloc;
import tn.esprim.tpfoyer.entities.Chambre;
import tn.esprim.tpfoyer.repository.BlocRepository;
import tn.esprim.tpfoyer.repository.ChambreRepository;

import java.util.HashSet;
import java.util.List;


@Service
@AllArgsConstructor
public class BlocServiceImpl implements IBlocService {

    private final BlocRepository blocRepository;
    private final ChambreRepository chambreRepository;

    @Override
    public List<Bloc> retrieveAllBlocs() {
        return blocRepository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long blocId) {
        return blocRepository.findById(blocId).get();
    }

    @Override
    public Bloc addBloc(Bloc b) {
        return blocRepository.save(b);
    }

    @Override
    public void removeBloc(Long blocId) {
        blocRepository.deleteById(blocId);
    }

    @Override
    public Bloc modifyBloc(Bloc bloc) {
        return blocRepository.save(bloc);
    }


    @Transactional
    @Override
    public Bloc affecterChambresABloc(List<Long> numChambers, Long idBloc) {


        Bloc bloc = blocRepository.findById(idBloc).orElseThrow(()-> new EntityNotFoundException(
            "bloc not found  " + idBloc));

        List<Chambre> chambres = chambreRepository.findAllByNumeroChambreIn(numChambers);

        if (chambres.size()!=new HashSet<>(numChambers).size()) throw new IllegalStateException("une ou plusieurs chambres sont introuvables");

        for (Chambre chambre : chambres) {
            if (chambre.getBloc() !=null && !chambre.getBloc().getIdBloc().equals(idBloc)) throw new IllegalStateException("la chambre "+chambre.getNumeroChambre()+"est deja affecté a un autre bloc ");
        }

        for (Chambre chambre : chambres) {
            chambre.setBloc(bloc);
        }
    return bloc;
    }
}