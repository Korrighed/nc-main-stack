package nc.annuaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import nc.annuaire.enums.ProfessionalStatus;

/**
 * Fiche d'annuaire d'un professionnel : identité, coordonnées, métier et communes d'exercice.
 * Table : professional (migration V4). Communes : table de liaison professional_city.
 */
@Getter
@Setter
@Entity
@Table(name = "professional")
public class Professional extends BaseEntity {

    /** Identifiant technique, généré par la base (colonne identity). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    /** Nom de famille, tous caractères acceptés (accents, tirets, apostrophes, espaces). Ex. "Wamytan". */
    @Column(name = "last_name", nullable = false, length = 255)
    private String lastName;

    /** Prénom(s), tous caractères acceptés (ex. "Rose-Marie"). */
    @Column(name = "first_name", nullable = false, length = 255)
    private String firstName;

    /** Téléphone au format international E.164 : +, indicatif pays, numéro, sans espace (ex. "+687271104"). */
    @Column(name = "phone", nullable = false, length = 16)
    private String phone;

    /** Adresse email, unique sans tenir compte de la casse ni des accents (ex. "m.wamytan@exemple.nc"). */
    @Column(name = "email", nullable = false, length = 254)
    private String email;

    /** Rue et numéro, facultatif (ex. "12 rue de l'Alma"). */
    @Column(name = "address", length = 255)
    private String address;

    /** État de la fiche, stocké en texte. ACTIVE à la création. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProfessionalStatus status = ProfessionalStatus.ACTIVE;

    /**
     * Métier exercé. Plusieurs fiches partagent le même métier (plusieurs-à-un).
     * LAZY : le métier n'est lu en base que lorsqu'on y accède.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profession_id", nullable = false)
    private Profession profession;

    /**
     * Communes où le professionnel exerce, au moins une (vérifié par l'API).
     * Plusieurs-à-plusieurs : chaque paire (fiche, commune) est une ligne de professional_city.
     * LAZY par défaut : les communes ne sont lues en base que lorsqu'on y accède.
     */
    @ManyToMany
    @JoinTable(
            name = "professional_city",
            joinColumns = @JoinColumn(name = "professional_id"),
            inverseJoinColumns = @JoinColumn(name = "city_id"))
    private Set<City> cities = new HashSet<>();
}
