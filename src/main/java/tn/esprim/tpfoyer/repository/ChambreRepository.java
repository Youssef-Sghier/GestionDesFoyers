package tn.esprim.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprim.tpfoyer.entities.Chambre;
import tn.esprim.tpfoyer.entities.Etudiant;
import tn.esprim.tpfoyer.entities.TypeChambre;

import java.util.Date;
import java.util.List;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    List<Chambre> findAllByNumeroChambreIn(List<Long> numChambers);
    @Query("SELECT c FROM Chambre c where c.bloc.foyer.universite.nomUniversite = ?1"
            )
    List<Chambre> getChambreParNomUniversite(String nomUniversite);



    @Query("SELECT e FROM Etudiant e WHERE e.ecole = ?1 AND e.dateNaissance < ?2")
    List<Etudiant> getEtudiantsPlusAgesParEcole(String ecole, Date dateLimite);

    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = ?1")
    List<Chambre> trouverparBloc(long idbloc);

    // Solution 1 : JPQL
    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :idBloc AND c.typeC = :typeC")
    List<Chambre> getChambresParBlocEtTypeJPQL(@Param("idBloc") long idBloc,
                                               @Param("typeC") TypeChambre typeC);

    // Solution 2 : Keywords (Spring déduit la requête du nom)
    List<Chambre> findByBlocIdBlocAndTypeC(long idBloc, TypeChambre typeC);




    @Query("SELECT c FROM Chambre c " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nom AND c.typeC = :type " +
            "AND NOT EXISTS (SELECT r FROM Reservation r WHERE r.chambre = c AND r.estValide = true " +
            "AND r.anneeUniversitaire BETWEEN :debut AND :fin)")
    List<Chambre> findNonReservees(@Param("nom") String nomUniversite,
                                   @Param("type") TypeChambre type,
                                   @Param("debut") Date debut,
                                   @Param("fin") Date fin);

    @Query("SELECT c FROM Chambre c WHERE c.bloc.foyer.universite IS NOT NULL " +
            "AND NOT EXISTS (SELECT r FROM Reservation r WHERE r.chambre = c AND r.estValide = true " +
            "AND r.anneeUniversitaire BETWEEN :debut AND :fin)")
    List<Chambre> findAllNonReservees(@Param("debut") Date debut, @Param("fin") Date fin);



    long countByTypeC(TypeChambre typeC);
}