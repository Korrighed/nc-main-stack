package nc.annuaire.mapper;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.CitySummaryDto;
import nc.annuaire.dto.ProfessionalDetailDto;
import nc.annuaire.dto.ProfessionalRequest;
import nc.annuaire.dto.ProfessionalSummaryDto;
import nc.annuaire.entity.City;
import nc.annuaire.entity.Profession;
import nc.annuaire.entity.Professional;
import org.springframework.stereotype.Component;

/**
 * Conversion des fiches en DTO. Écrit à la main, sans MapStruct.
 */
@Component
@RequiredArgsConstructor
public class ProfessionalMapper {

    /** Tri alphabétique français : "Le Mont-Dore" avant "Nouméa", accents ignorés dans l'ordre. */
    private static final Comparator<City> BY_FRENCH_NAME =
            Comparator.comparing(City::getName, Collator.getInstance(Locale.FRENCH));

    private final ReferenceMapper referenceMapper;

    /** Fiche → ligne de résultat de recherche. */
    public ProfessionalSummaryDto toSummaryDto(Professional professional) {
        return new ProfessionalSummaryDto(
                professional.getId(),
                professional.getLastName(),
                professional.getFirstName(),
                professional.getPhone(),
                professional.getEmail(),
                referenceMapper.toDto(professional.getProfession()),
                toSortedCities(professional));
    }

    /** Fiche → fiche détaillée (popup). */
    public ProfessionalDetailDto toDetailDto(Professional professional) {
        return new ProfessionalDetailDto(
                professional.getId(),
                professional.getLastName(),
                professional.getFirstName(),
                professional.getPhone(),
                professional.getEmail(),
                professional.getAddress(),
                professional.getStatus(),
                referenceMapper.toDto(professional.getProfession()),
                toSortedCities(professional),
                professional.getCreatedAt(),
                professional.getUpdatedAt());
    }

    /**
     * Recopie les données du formulaire dans l'entité (création ou modification), via les setters.
     * Le métier et les communes sont déjà résolus en entités par le service.
     */
    public void updateEntity(Professional target, ProfessionalRequest request,
                             Profession profession, Set<City> cities) {
        target.setLastName(request.lastName());
        target.setFirstName(request.firstName());
        target.setPhone(request.phone());
        target.setEmail(request.email());
        target.setAddress(request.address());
        target.setProfession(profession);
        // Seule la table de liaison change si seules les communes changent : Hibernate n'écrirait
        // pas la fiche et l'audit (updatedAt, updatedBy) resterait figé. On marque donc la fiche.
        if (!cityIds(target.getCities()).equals(cityIds(cities))) {
            target.markAsModified();
        }
        // On modifie la collection gérée par Hibernate au lieu de la remplacer :
        // Hibernate calcule alors les lignes de professional_city à ajouter et à supprimer.
        target.getCities().clear();
        target.getCities().addAll(cities);
    }

    /** Identifiants d'un ensemble de communes, pour comparer deux ensembles. */
    private static Set<Long> cityIds(Set<City> cities) {
        return cities.stream().map(City::getId).collect(Collectors.toSet());
    }

    /** Communes de la fiche, triées par nom, converties en DTO réduit. */
    private List<CitySummaryDto> toSortedCities(Professional professional) {
        return professional.getCities().stream()
                .sorted(BY_FRENCH_NAME)
                .map(referenceMapper::toSummaryDto)
                .toList();
    }
}
