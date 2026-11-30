package tn.esprit.abdelrahmenhamoudi4cce11.service;

import java.math.BigDecimal;
import java.util.List;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.CategorieVehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.StatutVehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeResumeDTO;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    VehiculeResponseDTO assignToAgence(Long idVehicule, Long idAgence);

    VehiculeResponseDTO assignToEquipement(Long idVehicule, Long idEquipement);

    VehiculeResponseDTO unassignFromEquipement(Long idVehicule, Long idEquipement);

    VehiculeResponseDTO addAndAssignToAgence(VehiculeRequestDTO dto, Long idAgence);

    // Recherches par Keywords (K1 à K10)
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleContenant(String motCle);

    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3MoinsChers();

    List<VehiculeResumeDTO> findByAgence(Long agenceId);

    List<VehiculeResumeDTO> findSansAgence();
}
