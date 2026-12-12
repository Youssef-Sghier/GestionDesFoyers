package tn.esprim.tpfoyer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprim.tpfoyer.dto.ReservationResponseDto;
import tn.esprim.tpfoyer.entities.Etudiant;
import tn.esprim.tpfoyer.entities.Reservation;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(source = "chambre.numeroChambre", target = "numeroChambre")
    @Mapping(source = "chambre.typeC", target = "typeChambre")
    @Mapping(source = "chambre.bloc.nomBloc", target = "nomBloc")
    ReservationResponseDto toResponseDto(Reservation reservation);

    List<ReservationResponseDto> toResponseDtoList(List<Reservation> reservations);

    // Utilisée automatiquement pour chaque Etudiant de la liste -> "Nom Prénom"
    default String etudiantToNomPrenom(Etudiant etudiant) {
        return etudiant == null ? null : etudiant.getNomEt() + " " + etudiant.getPrenomEt();
    }
}