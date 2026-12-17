package nc.annuaire.dto;

import java.util.List;

/**
 * Ligne de résultat de la recherche. Champs exigés par la consigne (nom, prénom, téléphone, email)
 * plus le métier et les communes. Adresse et statut réservés à la fiche détaillée.
 *
 * @param id         identifiant de la fiche
 * @param lastName   nom de famille
 * @param firstName  prénom(s)
 * @param phone      téléphone au format E.164 (ex. "+687271104")
 * @param email      adresse email
 * @param profession métier exercé
 * @param cities     communes d'exercice, triées par nom
 */
public record ProfessionalSummaryDto(
        Long id,
        String lastName,
        String firstName,
        String phone,
        String email,
        ProfessionDto profession,
        List<CitySummaryDto> cities) {
}
