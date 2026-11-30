package tn.esprit.abdelrahmenhamoudi4cce11.web.dto;

import java.math.BigDecimal;
import java.util.List;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.CategorieVehicule;
import tn.esprit.abdelrahmenhamoudi4cce11.domain.StatutVehicule;

/**
 * DTO détaillé : consultation d'un véhicule (attributs, nom de l'agence, libellés des équipements).
 */
public record VehiculeResponseDTO(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut,
        String agenceNom,
        List<String> equipements) {
}
