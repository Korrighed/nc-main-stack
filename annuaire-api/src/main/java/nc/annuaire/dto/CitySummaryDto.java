package nc.annuaire.dto;

/**
 * Commune d'exercice affichée sur une fiche : uniquement ce que la liste de résultats montre.
 *
 * @param id   identifiant de la commune
 * @param name nom affiché (ex. "Nouméa")
 */
public record CitySummaryDto(Long id, String name) {
}
