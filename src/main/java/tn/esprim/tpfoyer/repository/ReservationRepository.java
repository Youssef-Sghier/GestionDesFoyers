package tn.esprim.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprim.tpfoyer.entities.Reservation;

import java.util.Date;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
    @Query("SELECT COUNT(r) FROM Reservation r JOIN r.etudiants e " +
            "WHERE e.cin = :cin AND r.estValide = true " +
            "AND r.anneeUniversitaire BETWEEN :debut AND :fin")
    long countReservationsValides(@Param("cin") long cin,
                                  @Param("debut") Date debut,
                                  @Param("fin") Date fin);

    @Query("SELECT r FROM Reservation r JOIN r.etudiants e " +
            "WHERE e.cin = :cin AND r.estValide = true " +
            "AND r.anneeUniversitaire BETWEEN :debut AND :fin")
    List<Reservation> findReservationsValides(@Param("cin") long cin,
                                              @Param("debut") Date debut,
                                              @Param("fin") Date fin);

    @Query("SELECT r FROM Reservation r " +
            "WHERE r.chambre.bloc.foyer.universite.nomUniversite = :nom " +
            "AND r.anneeUniversitaire BETWEEN :debut AND :fin")
    List<Reservation> findByAnneeEtNomUniversite(@Param("nom") String nomUniversite,
                                                 @Param("debut") Date debut,
                                                 @Param("fin") Date fin);


    @Query("SELECT COUNT(e) FROM Reservation r JOIN r.etudiants e " +
            "WHERE r.chambre.idChambre = :idChambre AND r.estValide = true " +
            "AND r.anneeUniversitaire BETWEEN :debut AND :fin")
    long countEtudiantsParChambre(@Param("idChambre") long idChambre,
                                  @Param("debut") Date debut,
                                  @Param("fin") Date fin);




    @Query("SELECT r FROM Reservation r JOIN r.etudiants e WHERE e.cin = :cin")
    List<Reservation> findReservationsParCin(@Param("cin") long cin);

}