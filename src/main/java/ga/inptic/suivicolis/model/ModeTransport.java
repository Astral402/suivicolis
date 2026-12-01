package ga.inptic.suivicolis.model;

/**
 * Modes de transport entre agences. La disponibilite d'un mode depend de la geographie (route, port, aeroport)
 * et de la distance ; le prix est le tarif de base (poids x destination) multiplie par le coefficient du mode.
 */
public enum ModeTransport {
    SCOOTER("Scooter (livraison locale)", 30.0, 1.3, 0.5, 0),
    ROUTE("Route (camion)", 45.0, 1.3, 1.0, 0),
    BATEAU("Bateau", 25.0, 1.1, 0.9, 90),
    AVION("Avion", 500.0, 1.0, 2.0, 120);

    private final String libelle;
    private final double vitesseKmh;
    private final double coefficientRoute;
    private final double coefficientPrix;
    private final int attenteMinutes;

    ModeTransport(String libelle, double vitesseKmh, double coefficientRoute, double coefficientPrix, int attenteMinutes) {
        this.libelle = libelle;
        this.vitesseKmh = vitesseKmh;
        this.coefficientRoute = coefficientRoute;
        this.coefficientPrix = coefficientPrix;
        this.attenteMinutes = attenteMinutes;
    }

    public String getLibelle() { return libelle; }
    /** Vitesse moyenne en km/h. */
    public double getVitesseKmh() { return vitesseKmh; }
    /** Coefficient transformant la distance a vol d'oiseau en distance reellement parcourue. */
    public double getCoefficientRoute() { return coefficientRoute; }
    /** Coefficient applique au tarif de base. */
    public double getCoefficientPrix() { return coefficientPrix; }
    /** Temps fixe avant le depart (embarquement, formalites aeroportuaires...). */
    public int getAttenteMinutes() { return attenteMinutes; }
}
