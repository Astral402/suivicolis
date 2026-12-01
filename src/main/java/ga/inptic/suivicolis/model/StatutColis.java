package ga.inptic.suivicolis.model;

/** Statuts d'un colis, dans l'ordre strict imposé par la règle R1 (aucun retour en arrière). */
public enum StatutColis {
    ENREGISTRE("Enregistré"),
    EN_TRANSIT("En transit"),
    ARRIVE("Arrivé"),
    LIVRE("Livré");

    private final String libelle;

    StatutColis(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Statut qui doit suivre immédiatement celui-ci, ou null si c'est le dernier. */
    public StatutColis suivant() {
        StatutColis[] valeurs = values();
        return ordinal() < valeurs.length - 1 ? valeurs[ordinal() + 1] : null;
    }
}
