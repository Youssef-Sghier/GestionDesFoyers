package tn.esprim.tpfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprim.tpfoyer.dto.ReservationResponseDto;
import tn.esprim.tpfoyer.entities.*;
import tn.esprim.tpfoyer.mapper.ReservationMapper;
import tn.esprim.tpfoyer.repository.BlocRepository;
import tn.esprim.tpfoyer.repository.ChambreRepository;
import tn.esprim.tpfoyer.repository.EtudiantRepository;
import tn.esprim.tpfoyer.repository.ReservationRepository;
import tn.esprim.tpfoyer.utils.AnneeUniversitaire;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ChambreRepository chambreRepository;
    private final BlocRepository blocRepository;
    private final EtudiantRepository etudiantRepository;
    private final ReservationMapper reservationMapper;


    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> retrieveAllReservations() {
        return reservationMapper.toResponseDtoList(reservationRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> getReservationsParCinEtudiant(long cinEtudiant) {
        return reservationMapper.toResponseDtoList(reservationRepository.findReservationsParCin(cinEtudiant));
    }

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return reservationRepository.findById(reservationId).get();
    }

    @Override
    public Reservation addReservation(Reservation r) {
        return reservationRepository.save(r);
    }

    @Override
    public void removeReservation(String reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new EntityNotFoundException("Etudiant introuvable avec la cin : " + cinEtudiant);
        }

        LocalDate today = LocalDate.now();
        Date debut = AnneeUniversitaire.toDate(AnneeUniversitaire.debut(today));
        Date fin = AnneeUniversitaire.toDate(AnneeUniversitaire.fin(today));
        String annee = AnneeUniversitaire.libelle(today);

        if (reservationRepository.countReservationsValides(cinEtudiant, debut, fin) > 0) {
            throw new IllegalStateException("L'etudiant a deja une reservation valide pour " + annee);
        }

        for (Chambre chambre : chambreRepository.trouverparBloc(idBloc)) {
            String idReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc() + "-" + annee;
            Reservation reservation = reservationRepository.findById(idReservation).orElse(null);

            int occupees = (reservation != null && reservation.isEstValide() && reservation.getEtudiants() != null)
                    ? reservation.getEtudiants().size() : 0;
            if (occupees >= capacite(chambre.getTypeC())) {
                continue; // chambre pleine
            }

            if (reservation == null) {
                reservation = new Reservation();
                reservation.setIdReservation(idReservation);
                reservation.setEtudiants(new HashSet<>());
            }
            reservation.setAnneeUniversitaire(debut);
            reservation.setEstValide(true);
            reservation.setChambre(chambre);
            reservation = reservationRepository.save(reservation);

            if (reservation.getEtudiants() == null) reservation.setEtudiants(new HashSet<>());
            if (etudiant.getReservations() == null) etudiant.setReservations(new HashSet<>());
            reservation.getEtudiants().add(etudiant);
            etudiant.getReservations().add(reservation);   // Etudiant = côté propriétaire du ManyToMany
            etudiantRepository.save(etudiant);
            return reservation;
        }
        throw new IllegalStateException("Aucune chambre disponible dans le bloc " + bloc.getNomBloc());
    }

    private int capacite(TypeChambre type) {
        if (type == null) return 0;
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }
    @Override
    @Transactional
    public Reservation annulerReservation(long cinEtudiant) {
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new EntityNotFoundException("Etudiant introuvable avec la cin : " + cinEtudiant);
        }

        LocalDate today = LocalDate.now();
        Date debut = AnneeUniversitaire.toDate(AnneeUniversitaire.debut(today));
        Date fin = AnneeUniversitaire.toDate(AnneeUniversitaire.fin(today));

        Reservation reservation = reservationRepository.findReservationsValides(cinEtudiant, debut, fin)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Aucune reservation valide pour cet etudiant"));

        // désaffecter l'étudiant
        reservation.getEtudiants().remove(etudiant);
        etudiant.getReservations().remove(reservation);

        // plus personne dans la chambre : réservation invalide + chambre désaffectée
        if (reservation.getEtudiants().isEmpty()) {
            reservation.setEstValide(false);
            Chambre chambre = reservation.getChambre();
            if (chambre != null && chambre.getReservations() != null) {
                chambre.getReservations().remove(reservation);
            }
            reservation.setChambre(null);
        }
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite) {
        LocalDate d = AnneeUniversitaire.toLocalDate(anneeUniversite);
        return reservationRepository.findByAnneeEtNomUniversite(
                nomUniversite,
                AnneeUniversitaire.toDate(AnneeUniversitaire.debut(d)),
                AnneeUniversitaire.toDate(AnneeUniversitaire.fin(d)));
    }

}