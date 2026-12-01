package ga.inptic.suivicolis.util;

import ga.inptic.suivicolis.exception.RegleMetierException;

/** Confirmation avant suppression (S2) : l'API exige ?confirmer=true sur chaque DELETE. */
public final class Confirmation {

    private Confirmation() {
    }

    public static void exiger(boolean confirmer) {
        if (!confirmer) {
            throw new RegleMetierException("Suppression non confirmée : ajoutez le paramètre confirmer=true à la requête");
        }
    }
}
