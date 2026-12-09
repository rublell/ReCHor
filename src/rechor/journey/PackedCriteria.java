package rechor.journey;

import rechor.Preconditions;

/**
 * Encodage d'un critère d'optimisation (heure de départ optionnelle, heure d'arrivée,
 * nombre de changements et charge utile) dans un {@code long}.
 *
 * <pre>
 * bits 63..51  heure de départ (complémentée, 0 = absente)
 * bits 50..39  heure d'arrivée
 * bits 38..32  nombre de changements
 * bits 31..0   charge utile
 * </pre>
 *
 * Les heures sont exprimées en minutes depuis minuit et doivent être comprises
 * dans l'intervalle [-240, 2880[.
 */
public final class PackedCriteria {
    private static final int TIME_BITS = 12;
    private static final int CHANGES_BITS = 7;
    private static final int PAYLOAD_BITS = 32;

    private static final int CHANGES_SHIFT = PAYLOAD_BITS;
    private static final int ARR_SHIFT = CHANGES_SHIFT + CHANGES_BITS;
    private static final int DEP_SHIFT = ARR_SHIFT + TIME_BITS;

    private static final long TIME_MASK = (1L << TIME_BITS) - 1;
    private static final long CHANGES_MASK = (1L << CHANGES_BITS) - 1;
    private static final long PAYLOAD_MASK = (1L << PAYLOAD_BITS) - 1;

    private static final int MIN_MINS = -240;
    private static final int MAX_MINS_EXCLUSIVE = 2880;
    private static final int MAX_CHANGES = (int) CHANGES_MASK;

    private PackedCriteria() {}

    /**
     * Empaquette un critère sans heure de départ.
     *
     * @param arrMins heure d'arrivée, en minutes depuis minuit
     * @param changes nombre de changements (au plus 127)
     * @param payload charge utile
     * @return le critère empaqueté
     * @throws IllegalArgumentException si l'heure d'arrivée ou le nombre de changements est invalide
     */
    public static long pack(int arrMins, int changes, int payload) {
        Preconditions.checkArgument(isValidTime(arrMins));
        Preconditions.checkArgument(changes >= 0 && changes <= MAX_CHANGES);

        return ((long) (arrMins - MIN_MINS) << ARR_SHIFT)
                | ((long) changes << CHANGES_SHIFT)
                | Integer.toUnsignedLong(payload);
    }

    /** Retourne vrai si et seulement si le critère contient une heure de départ. */
    public static boolean hasDepMins(long criteria) {
        return (criteria >>> DEP_SHIFT) != 0;
    }

    /**
     * Retourne l'heure de départ du critère.
     *
     * @throws IllegalArgumentException si le critère n'a pas d'heure de départ
     */
    public static int depMins(long criteria) {
        Preconditions.checkArgument(hasDepMins(criteria));
        return (int) (TIME_MASK - (criteria >>> DEP_SHIFT)) + MIN_MINS;
    }

    /** Retourne l'heure d'arrivée du critère. */
    public static int arrMins(long criteria) {
        return (int) ((criteria >>> ARR_SHIFT) & TIME_MASK) + MIN_MINS;
    }

    /** Retourne le nombre de changements du critère. */
    public static int changes(long criteria) {
        return (int) ((criteria >>> CHANGES_SHIFT) & CHANGES_MASK);
    }

    /** Retourne la charge utile du critère. */
    public static int payload(long criteria) {
        return (int) (criteria & PAYLOAD_MASK);
    }

    /**
     * Retourne vrai si et seulement si {@code criteria1} domine ou est égal à {@code criteria2}.
     *
     * @throws IllegalArgumentException si un seul des deux critères a une heure de départ
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2) {
        boolean dep1 = hasDepMins(criteria1);
        Preconditions.checkArgument(dep1 == hasDepMins(criteria2));

        return arrMins(criteria1) <= arrMins(criteria2)
                && changes(criteria1) <= changes(criteria2)
                && (!dep1 || depMins(criteria1) >= depMins(criteria2));
    }

    /** Retourne le critère sans heure de départ. */
    public static long withoutDepMins(long criteria) {
        return criteria & ~(TIME_MASK << DEP_SHIFT);
    }

    /**
     * Retourne le critère avec l'heure de départ donnée (remplace l'éventuelle heure existante).
     *
     * @throws IllegalArgumentException si l'heure de départ est invalide
     */
    public static long withDepMins(long criteria, int depMins) {
        Preconditions.checkArgument(isValidTime(depMins));
        long complemented = TIME_MASK - (depMins - MIN_MINS);
        return withoutDepMins(criteria) | (complemented << DEP_SHIFT);
    }

    /**
     * Retourne le critère avec un changement de plus.
     *
     * @throws IllegalArgumentException si le nombre de changements dépasserait 127
     */
    public static long withAdditionalChange(long criteria) {
        Preconditions.checkArgument(changes(criteria) < MAX_CHANGES);
        return criteria + (1L << CHANGES_SHIFT);
    }

    /** Retourne le critère avec la charge utile donnée. */
    public static long withPayload(long criteria, int payload) {
        return (criteria & ~PAYLOAD_MASK) | Integer.toUnsignedLong(payload);
    }

    private static boolean isValidTime(int mins) {
        return mins >= MIN_MINS && mins < MAX_MINS_EXCLUSIVE;
    }
}
