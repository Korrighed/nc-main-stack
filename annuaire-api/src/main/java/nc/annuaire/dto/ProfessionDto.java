package nc.annuaire.dto;

/**
 * Métier envoyé au front (liste déroulante, libellé affiché sur une fiche).
 *
 * @param id    identifiant du métier
 * @param label libellé affiché (ex. "Kinésithérapeute")
 */
public record ProfessionDto(Long id, String label) {
}
