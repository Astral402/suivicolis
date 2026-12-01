package ga.inptic.suivicolis.util;

import ga.inptic.suivicolis.exception.RegleMetierException;
import ga.inptic.suivicolis.model.Agence;
import ga.inptic.suivicolis.model.ModeTransport;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Regles de choix du mode de transport :
 * - meme agence (meme ville) : livraison locale en scooter, sans choix ;
 * - route : si les deux agences sont accessibles par la route ;
 * - bateau : si les deux agences ont un port ;
 * - avion : si les deux agences ont un aeroport et que la distance atteint 100 km.
 */
public final class Transport {

    public static final double DISTANCE_MIN_AVION_KM = 100.0;
    private static final long LIVRAISON_FINALE_MINUTES = 45;
    private static final long LIVRAISON_LOCALE_MINUTES = 60;

    private Transport() {
    }

    public static boolean memeAgence(Agence a, Agence b) {
        return a.getId() != null && a.getId().equals(b.getId());
    }

    /** Distance a vol d'oiseau entre deux agences, ou null si les coordonnees sont inconnues. */
    public static Double distanceAgencesKm(Agence a, Agence b) {
        if (a.getLatitude() == null || a.getLongitude() == null || b.getLatitude() == null || b.getLongitude() == null) {
            return null;
        }
        return Geo.distanceKm(a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude());
    }

    public static List<ModeTransport> disponibles(Agence origine, Agence destination) {
        if (memeAgence(origine, destination)) {
            return List.of(ModeTransport.SCOOTER);
        }
        Double distance = distanceAgencesKm(origine, destination);
        List<ModeTransport> modes = new ArrayList<>();
        if (vrai(origine.getRoutier()) && vrai(destination.getRoutier())) {
            modes.add(ModeTransport.ROUTE);
        }
        if (vrai(origine.getPortuaire()) && vrai(destination.getPortuaire())) {
            modes.add(ModeTransport.BATEAU);
        }
        if (vrai(origine.getAeroport()) && vrai(destination.getAeroport())
                && (distance == null || distance >= DISTANCE_MIN_AVION_KM)) {
            modes.add(ModeTransport.AVION);
        }
        if (modes.isEmpty()) {
            throw new RegleMetierException("Aucun mode de transport n'est disponible entre " + origine.getVille()
                    + " et " + destination.getVille());
        }
        return modes;
    }

    /** Mode demande s'il est disponible, sinon erreur ; sans demande, le mode disponible le moins cher. */
    public static ModeTransport resoudre(Agence origine, Agence destination, ModeTransport demande) {
        List<ModeTransport> modes = disponibles(origine, destination);
        if (demande == null) {
            return modes.stream().min(Comparator.comparingDouble(ModeTransport::getCoefficientPrix)).orElseThrow();
        }
        if (!modes.contains(demande)) {
            throw new RegleMetierException("Le mode « " + demande.getLibelle() + " » n'est pas disponible entre "
                    + origine.getVille() + " et " + destination.getVille() + ". Modes possibles : "
                    + modes.stream().map(ModeTransport::getLibelle).collect(Collectors.joining(", ")));
        }
        return demande;
    }

    public static BigDecimal appliquerCoefficient(BigDecimal base, ModeTransport mode) {
        return base.multiply(BigDecimal.valueOf(mode.getCoefficientPrix())).setScale(0, RoundingMode.HALF_UP);
    }

    /** Duree estimee de bout en bout (trajet entre agences + livraison finale), ou null si la distance est inconnue. */
    public static Long dureeEstimeeMinutes(Agence origine, Agence destination, ModeTransport mode) {
        if (memeAgence(origine, destination)) {
            return LIVRAISON_LOCALE_MINUTES;
        }
        Double distance = distanceAgencesKm(origine, destination);
        if (distance == null) {
            return null;
        }
        return Math.round(distance * mode.getCoefficientRoute() / mode.getVitesseKmh() * 60.0)
                + mode.getAttenteMinutes() + LIVRAISON_FINALE_MINUTES;
    }

    private static boolean vrai(Boolean valeur) {
        return Boolean.TRUE.equals(valeur);
    }
}
