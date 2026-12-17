package nc.annuaire.repository;

import java.util.List;
import java.util.Optional;
import nc.annuaire.entity.Professional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Accès à la table professional.
 * JpaSpecificationExecutor ajoute findAll(Specification) : requête construite selon les filtres reçus.
 */
public interface ProfessionalRepository extends JpaRepository<Professional, Long>, JpaSpecificationExecutor<Professional> {

    /**
     * Recherche filtrée, triée. Le métier et les communes sont chargés dans la même requête SQL
     * (EntityGraph) : évite une requête supplémentaire par fiche (problème N+1).
     */
    @Override
    @EntityGraph(attributePaths = {"profession", "cities"})
    List<Professional> findAll(Specification<Professional> specification, Sort sort);

    /**
     * Une fiche avec son métier et ses communes, chargés dans la même requête (popup, modification).
     * Méthode dérivée : Spring lit "find...ById" et écrit la requête ; "WithRelations" n'est qu'un libellé.
     */
    @EntityGraph(attributePaths = {"profession", "cities"})
    Optional<Professional> findWithRelationsById(Long id);

    /** Vrai si une fiche utilise déjà cet email (comparaison sans casse ni accents : collation fr_ci_ai). */
    boolean existsByEmail(String email);

    /** Vrai si une autre fiche que celle d'identifiant id utilise déjà cet email (cas de la modification). */
    boolean existsByEmailAndIdNot(String email, Long id);
}
