package nc.annuaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Métier exercé par un professionnel (référentiel rempli par Flyway).
 * Table : profession (migration V1).
 */
@Getter
@Setter
@Entity
@Table(name = "profession")
public class Profession extends BaseEntity {

    /** Identifiant technique, généré par la base (colonne identity). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    /** Libellé du métier, unique sans tenir compte de la casse ni des accents (collation fr_ci_ai). */
    @Column(name = "label", nullable = false, length = 100)
    private String label;
}
