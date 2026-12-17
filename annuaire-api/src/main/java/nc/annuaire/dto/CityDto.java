package nc.annuaire.dto;

import nc.annuaire.enums.Province;

/**
 * Commune envoyée au front pour la liste déroulante de recherche et le formulaire.
 *
 * @param id         identifiant de la commune
 * @param name       nom affiché (ex. "Poya Nord")
 * @param postalCode code postal (ex. "98827")
 * @param province   province de rattachement
 */
public record CityDto(Long id, String name, String postalCode, Province province) {
}
