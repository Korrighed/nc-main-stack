package nc.annuaire.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import nc.annuaire.entity.City;
import nc.annuaire.entity.Professional;
import nc.annuaire.enums.ProfessionalStatus;
import nc.annuaire.enums.Province;
import org.springframework.data.jpa.domain.Specification;

/**
 * Critères de recherche des fiches, construits avec l'API Criteria de JPA.
 * Classe utilitaire : uniquement des méthodes statiques, jamais instanciée.
 */
public final class ProfessionalSpecifications {

    private ProfessionalSpecifications() {
    }

    /**
     * Fiches ACTIVE correspondant aux filtres fournis. Un filtre null est ignoré.
     * Les filtres se combinent (ET logique).
     *
     * @param professionId identifiant du métier, ou null
     * @param cityId       identifiant d'une commune d'exercice, ou null
     * @param province     province d'au moins une commune d'exercice, ou null
     */
    public static Specification<Professional> search(Long professionId, Long cityId, Province province) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Seules les fiches actives apparaissent dans la recherche publique.
            predicates.add(builder.equal(root.get("status"), ProfessionalStatus.ACTIVE));

            if (professionId != null) {
                predicates.add(builder.equal(root.get("profession").get("id"), professionId));
            }

            if (cityId != null || province != null) {
                // Jointure dédiée au filtrage, distincte du chargement des communes (EntityGraph) :
                // la fiche garde toutes ses communes, pas seulement celle qui correspond au filtre.
                Join<Professional, City> city = root.join("cities", JoinType.INNER);
                if (cityId != null) {
                    predicates.add(builder.equal(city.get("id"), cityId));
                }
                if (province != null) {
                    predicates.add(builder.equal(city.get("province"), province));
                }
                // Une fiche présente dans plusieurs communes de la province ne doit sortir qu'une fois.
                query.distinct(true);
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
