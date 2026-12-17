package nc.annuaire.enums;

/**
 * État d'une fiche d'annuaire.
 * Stocké en base sous forme de texte (nom de la constante), voir {@code @Enumerated(EnumType.STRING)}.
 */
public enum ProfessionalStatus {

    /** Fiche visible dans la recherche publique (valeur à la création). */
    ACTIVE,

    /** Fiche conservée en base mais masquée de la recherche publique. */
    INACTIVE
}
