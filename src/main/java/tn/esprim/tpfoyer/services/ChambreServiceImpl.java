package tn.esprim.tpfoyer.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprim.tpfoyer.entities.Bloc;
import tn.esprim.tpfoyer.entities.Chambre;
import tn.esprim.tpfoyer.entities.TypeChambre;
import tn.esprim.tpfoyer.repository.BlocRepository;
import tn.esprim.tpfoyer.repository.ChambreRepository;
import tn.esprim.tpfoyer.repository.ReservationRepository;
import tn.esprim.tpfoyer.utils.AnneeUniversitaire;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class ChambreServiceImpl implements IChambreService {

    private final ChambreRepository chambreRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> retrieveChambreswithUniversityName(String nomUniversite) {
        return chambreRepository.getChambreParNomUniversite(nomUniversite);
    }


    @Override
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return chambreRepository.getChambresParBlocEtTypeJPQL(idBloc, typeC);
    }

    @Override
    public List<Chambre> getChambresParBlocEtTypeKeywords(long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocIdBlocAndTypeC(idBloc, typeC);
    }


    @Override
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type) {
        LocalDate today = LocalDate.now();
        return chambreRepository.findNonReservees(nomUniversite, type,
                AnneeUniversitaire.toDate(AnneeUniversitaire.debut(today)),
                AnneeUniversitaire.toDate(AnneeUniversitaire.fin(today)));
    }

    @Override
    //@Scheduled(fixedRate = 60000)
    // toutes les 60 s pour la démo
    public void afficherChambresNonReservees() {
        LocalDate today = LocalDate.now();
        Date debut = AnneeUniversitaire.toDate(AnneeUniversitaire.debut(today));
        Date fin = AnneeUniversitaire.toDate(AnneeUniversitaire.fin(today));

        Map<String, List<Chambre>> parUniversite = chambreRepository.findAllNonReservees(debut, fin).stream()
                .collect(Collectors.groupingBy(
                        c -> c.getBloc().getFoyer().getUniversite().getNomUniversite(),
                        TreeMap::new, Collectors.toList()));

        log.info("=== Chambres non reservees pour l'annee universitaire {} ===", AnneeUniversitaire.libelle(today));
        if (parUniversite.isEmpty()) log.info("Aucune chambre non reservee");
        parUniversite.forEach((universite, chambres) -> {
            log.info("Universite {} : {} chambre(s) non reservee(s)", universite, chambres.size());
            chambres.forEach(c -> log.info("   chambre n°{} ({}) - bloc {}",
                    c.getNumeroChambre(), c.getTypeC(), c.getBloc().getNomBloc()));
        });
    }
    private final BlocRepository blocRepository;
    @Override
    //@Scheduled(cron = "0 * * * * *")   // toutes les minutes
    public void listeChambresParBloc() {
        for (Bloc bloc : blocRepository.findAll()) {
            log.info("Bloc => {} ayant une capacité {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            List<Chambre> chambres = chambreRepository.trouverparBloc(bloc.getIdBloc());
            if (chambres.isEmpty()) {
                log.info("Pas de chambre disponible dans ce bloc");
            } else {
                log.info("La liste des chambres pour ce bloc:");
                chambres.forEach(c -> log.info("NumChambre: {} type: {}", c.getNumeroChambre(), c.getTypeC()));
            }
        }
    }

    @Override
    //@Scheduled(cron = "0 */5 * * * *")   // toutes les 5 minutes
    public void pourcentageChambreParTypeChambre() {
        long total = chambreRepository.count();
        log.info("Nombre total des chambre: {}", total);
        for (TypeChambre type : TypeChambre.values()) {
            long nb = chambreRepository.countByTypeC(type);
            double pourcentage = total == 0 ? 0.0 : Math.round(nb * 10000.0 / total) / 100.0;
            log.info("Le pourcentage des chambres pour le type {} est egale à {}", type, pourcentage);
        }
    }



    private final ReservationRepository reservationRepository;
    @Override
    @Scheduled(cron = "0 * * * * *")   // toutes les 5 minutes
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        LocalDate today = LocalDate.now();
        Date debut = AnneeUniversitaire.toDate(AnneeUniversitaire.debut(today));
        Date fin = AnneeUniversitaire.toDate(AnneeUniversitaire.fin(today));

        for (Chambre chambre : chambreRepository.findAll()) {
            long occupees = reservationRepository.countEtudiantsParChambre(chambre.getIdChambre(), debut, fin);
            long disponibles = capacite(chambre.getTypeC()) - occupees;
            if (disponibles <= 0) {
                log.info("La chambre {} {} est complete", chambre.getTypeC(), chambre.getNumeroChambre());
            } else {
                log.info("Le nombre de place disponible pour la chambre {} {} est {}",
                        chambre.getTypeC(), chambre.getNumeroChambre(), disponibles);
            }
        }
    }

    private int capacite(TypeChambre type) {
        if (type == null) return 0;
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }

}