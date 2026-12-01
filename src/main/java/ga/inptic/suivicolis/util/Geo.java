package ga.inptic.suivicolis.util;

import ga.inptic.suivicolis.exception.RegleMetierException;

/** Calculs geographiques : distance a vol d'oiseau (formule de Haversine) et controle des coordonnees GPS. */
public final class Geo {

    private static final double RAYON_TERRE_KM = 6371.0;

    private Geo() {
    }

    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return RAYON_TERRE_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** Latitude et longitude doivent etre absentes toutes les deux, ou presentes et valides. */
    public static void verifier(Double latitude, Double longitude) {
        if ((latitude == null) != (longitude == null)) {
            throw new RegleMetierException("La latitude et la longitude doivent être renseignées ensemble");
        }
        if (latitude != null && (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180)) {
            throw new RegleMetierException("Coordonnées GPS invalides (latitude entre -90 et 90, longitude entre -180 et 180)");
        }
    }
}
