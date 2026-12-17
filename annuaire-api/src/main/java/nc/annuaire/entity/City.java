package nc.annuaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import nc.annuaire.enums.Province;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Commune de Nouvelle-Calédonie dans une province (référentiel rempli par Flyway).
 * Poya, à cheval sur deux provinces, correspond à deux lignes.
 * Table : city (migration V1).
 */
@Getter
@Setter
@Entity
@Table(name = "city")
public class City extends BaseEntity {

    /** Identifiant technique, généré par la base (colonne identity). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    /** Nom affiché de la commune, avec accents, unique (ex. "Koumac", "Poya Nord"). */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** Code officiel INSEE de la commune, unique avec la province (ex. "98812"). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "insee_code", nullable = false, length = 5)
    private String inseeCode;

    /** Code postal à 5 chiffres commençant par 988 (ex. "98850"). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "postal_code", nullable = false, length = 5)
    private String postalCode;

    /** Province de rattachement, stockée en texte (nom de la constante). */
    @Enumerated(EnumType.STRING)
    @Column(name = "province", nullable = false, length = 20)
    private Province province;
}
