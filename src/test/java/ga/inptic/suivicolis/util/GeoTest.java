package ga.inptic.suivicolis.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ga.inptic.suivicolis.exception.RegleMetierException;
import org.junit.jupiter.api.Test;

class GeoTest {

    @Test
    void distanceKm_unDegreDeLongitudeALEquateurFaitEnviron111Km() {
        assertThat(Geo.distanceKm(0, 0, 0, 1)).isBetween(111.0, 111.4);
    }

    @Test
    void distanceKm_estNulleEntreDeuxPointsIdentiques() {
        assertThat(Geo.distanceKm(0.39, 9.45, 0.39, 9.45)).isZero();
    }

    @Test
    void verifier_refuseDesCoordonneesHorsLimites() {
        assertThatThrownBy(() -> Geo.verifier(95.0, 10.0)).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> Geo.verifier(10.0, null)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void verifier_accepteDesCoordonneesValidesOuAbsentes() {
        Geo.verifier(0.39, 9.45);
        Geo.verifier(null, null);
    }
}
