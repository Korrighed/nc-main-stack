package nc.annuaire.enums;

/**
 * Province de Nouvelle-Calédonie à laquelle appartient une commune.
 * Stockée en base sous forme de texte (nom de la constante), voir {@code @Enumerated(EnumType.STRING)}.
 */
public enum Province {

    /** Province Sud (Nouméa, Dumbéa, Mont-Dore, Païta...). */
    SUD,

    /** Province Nord (Koné, Koumac, Poindimié...). */
    NORD,

    /** Province des îles Loyauté (Lifou, Maré, Ouvéa). */
    ILES_LOYAUTE
}
