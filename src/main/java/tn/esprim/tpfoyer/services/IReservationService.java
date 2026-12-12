package tn.esprim.tpfoyer.services;

import tn.esprim.tpfoyer.dto.ReservationResponseDto;
import tn.esprim.tpfoyer.entities.Reservation;

import java.util.Date;
import java.util.List;

public interface IReservationService {


    Reservation retrieveReservation(String reservationId);

    Reservation addReservation(Reservation r);

    void removeReservation(String reservationId);

    Reservation modifyReservation(Reservation reservation);
    Reservation ajouterReservation(long idBloc, long cinEtudiant);
    Reservation annulerReservation(long cinEtudiant);
    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite);

    List<ReservationResponseDto> retrieveAllReservations();


    List<ReservationResponseDto> getReservationsParCinEtudiant(long cinEtudiant);
}