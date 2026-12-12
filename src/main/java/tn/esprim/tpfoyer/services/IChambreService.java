package tn.esprim.tpfoyer.services;

import tn.esprim.tpfoyer.entities.Chambre;
import tn.esprim.tpfoyer.entities.TypeChambre;

import java.util.List;

public interface IChambreService {

    List<Chambre> retrieveAllChambres();

    Chambre retrieveChambre(Long chambreId);

    Chambre addChambre(Chambre c);

    void removeChambre(Long chambreId);

    Chambre modifyChambre(Chambre chambre);

    List<Chambre> retrieveChambreswithUniversityName(String nomUniversite);

    List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC);          // JPQL
    List<Chambre> getChambresParBlocEtTypeKeywords(long idBloc, TypeChambre typeC);  // Keywords



    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type);

    void afficherChambresNonReservees();

    void listeChambresParBloc();

    void pourcentageChambreParTypeChambre();

    void nbPlacesDisponibleParChambreAnneeEnCours();
}