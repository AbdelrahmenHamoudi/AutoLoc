package tn.esprit.abdelrahmenhamoudi4cce11.web.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.Equipement;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.Vehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeResumeDTO;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    // 1. Entité -> DTO détaillé
    @Mapping(target = "id", source = "idVehicule")
    @Mapping(target = "agenceNom", source = "agence.nom")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    // 2. Entité -> DTO résumé (l'identifiant s'appelle idVehicule dans l'entité)
    @Mapping(target = "id", source = "idVehicule")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    // 3. DTO -> Entité
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)       // résolue par le service à partir de agenceId
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    // 3 bis. Mise à jour d'une entité existante (PUT) : le statut n'est pas saisissable
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    void updateEntity(VehiculeRequestDTO dto, @MappingTarget Vehicule vehicule);

    // 4. Conversion d'un élément de la collection d'équipements
    default String toLibelle(Equipement equipement) {
        return equipement.getLibelle();
    }
}
