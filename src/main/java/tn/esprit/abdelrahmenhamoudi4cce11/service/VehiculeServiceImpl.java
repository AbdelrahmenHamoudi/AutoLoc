package tn.esprit.abdelrahmenhamoudi4cce11.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.Agence;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.CategorieVehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.Equipement;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.StatutVehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.Vehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.exception.ResourceAlreadyExistsException;
import tn.esprit.abdelrahmenhamoudi4cce11.exception.ResourceNotFoundException;
import tn.esprit.abdelrahmenhamoudi4cce11.repository.IAgenceRepository;
import tn.esprit.abdelrahmenhamoudi4cce11.repository.IEquipementRepository;
import tn.esprit.abdelrahmenhamoudi4cce11.repository.IVehiculeRepository;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.dto.VehiculeResumeDTO;
import tn.esprit.abdelrahmenhamoudi4cce11.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private static final String RESSOURCE = "Vehicule";

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        // K6 : une immatriculation déjà utilisée est refusée (409)
        verifierImmatriculationLibre(dto.immatriculation());
        // 1. DTO -> entité (id ignoré, statut DISPONIBLE)
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        // 2. l'agence est résolue par le service (404 si inexistante)
        vehicule.setAgence(chargerAgence(dto.agenceId()));
        // 3. enregistrement puis conversion dans la transaction
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        return vehiculeMapper.toDto(chargerVehicule(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto) {
        Vehicule existant = chargerVehicule(id);
        if (!Objects.equals(existant.getImmatriculation(), dto.immatriculation())) {
            verifierImmatriculationLibre(dto.immatriculation());
        }
        vehiculeMapper.updateEntity(dto, existant);
        existant.setAgence(chargerAgence(dto.agenceId()));
        return vehiculeMapper.toDto(vehiculeRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESSOURCE, id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VehiculeResponseDTO assignToAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = chargerVehicule(idVehicule);
        vehicule.setAgence(chargerAgence(idAgence));
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponseDTO assignToEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = chargerVehicule(idVehicule);
        vehicule.getEquipements().add(chargerEquipement(idEquipement));
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponseDTO unassignFromEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = chargerVehicule(idVehicule);
        Equipement equipement = chargerEquipement(idEquipement);
        if (!vehicule.getEquipements().remove(equipement)) {
            throw new IllegalArgumentException(
                    "L'equipement " + idEquipement + " n'est pas affecte au vehicule " + idVehicule);
        }
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponseDTO addAndAssignToAgence(VehiculeRequestDTO dto, Long idAgence) {
        if (!Objects.equals(dto.agenceId(), idAgence)) {
            throw new IllegalArgumentException(
                    "L'agence du corps (" + dto.agenceId() + ") differe de celle de l'URL (" + idAgence + ")");
        }
        return create(dto);
    }

    // ---------- Recherches par Keywords (K1 à K10) ----------

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContenant(String motCle) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByImmatriculation(String immatriculation) {
        return vehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIsNull());
    }

    // ---------- Méthodes utilitaires ----------

    private Vehicule chargerVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESSOURCE, id));
    }

    private Agence chargerAgence(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    }

    private Equipement chargerEquipement(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
    }

    private void verifierImmatriculationLibre(String immatriculation) {
        if (vehiculeRepository.existsByImmatriculation(immatriculation)) {
            throw new ResourceAlreadyExistsException(
                    "L'immatriculation " + immatriculation + " est deja utilisee par un autre vehicule");
        }
    }
}
