package nc.annuaire.mapper;

import nc.annuaire.dto.CityDto;
import nc.annuaire.dto.CitySummaryDto;
import nc.annuaire.dto.ProfessionDto;
import nc.annuaire.entity.City;
import nc.annuaire.entity.Profession;
import org.springframework.stereotype.Component;

/**
 * Conversion des référentiels (métiers, communes) en DTO. Écrit à la main, sans MapStruct.
 */
@Component
public class ReferenceMapper {

    /** Métier → DTO. */
    public ProfessionDto toDto(Profession profession) {
        return new ProfessionDto(profession.getId(), profession.getLabel());
    }

    /** Commune → DTO complet (liste déroulante). */
    public CityDto toDto(City city) {
        return new CityDto(city.getId(), city.getName(), city.getPostalCode(), city.getProvince());
    }

    /** Commune → DTO réduit (affichage sur une fiche). */
    public CitySummaryDto toSummaryDto(City city) {
        return new CitySummaryDto(city.getId(), city.getName());
    }
}
