package nc.annuaire.dto;

import java.time.Instant;
import java.util.List;
import nc.annuaire.enums.ProfessionalStatus;

/**
 * Fiche détaillée, affichée dans la popup de modification.
 * Reprend la ligne de recherche, plus l'adresse, le statut et les dates d'audit.
 *
 * @param id         identifiant de la fiche
 * @param lastName   nom de famille
 * @param firstName  prénom(s)
 * @param phone      téléphone au format E.164
 * @param email      adresse email
 * @param address    rue et numéro, ou null
 * @param status     état de la fiche (ACTIVE, INACTIVE)
 * @param profession métier exercé
 * @param cities     communes d'exercice, triées par nom
 * @param createdAt  date de création
 * @param updatedAt  date de dernière modification
 */
public record ProfessionalDetailDto(
        Long id,
        String lastName,
        String firstName,
        String phone,
        String email,
        String address,
        ProfessionalStatus status,
        ProfessionDto profession,
        List<CitySummaryDto> cities,
        Instant createdAt,
        Instant updatedAt) {
}
