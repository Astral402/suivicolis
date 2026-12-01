package ga.inptic.suivicolis.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ga.inptic.suivicolis.exception.RegleMetierException;
import ga.inptic.suivicolis.model.Agence;
import ga.inptic.suivicolis.model.ModeTransport;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransportTest {

    private Agence agence(Long id, String ville, double lat, double lng, boolean route, boolean port, boolean aeroport) {
        Agence a = new Agence();
        a.setId(id);
        a.setVille(ville);
        a.setLatitude(lat);
        a.setLongitude(lng);
        a.setRoutier(route);
        a.setPortuaire(port);
        a.setAeroport(aeroport);
        return a;
    }

    private final Agence libreville = agence(1L, "Libreville", 0.3901, 9.4544, true, true, true);
    private final Agence portGentil = agence(2L, "Port-Gentil", -0.7193, 8.7815, false, true, true);
    private final Agence franceville = agence(3L, "Franceville", -1.6333, 13.5833, true, false, true);

    @Test
    void memeVille_laLivraisonEstToujoursEnScooter() {
        assertThat(Transport.disponibles(libreville, libreville)).containsExactly(ModeTransport.SCOOTER);
    }

    @Test
    void portGentil_neSeRejointPasParLaRoute() {
        List<ModeTransport> modes = Transport.disponibles(libreville, portGentil);

        assertThat(modes).containsExactlyInAnyOrder(ModeTransport.BATEAU, ModeTransport.AVION);
        assertThat(modes).doesNotContain(ModeTransport.ROUTE, ModeTransport.SCOOTER);
    }

    @Test
    void franceville_sAtteintParLaRouteOuParAvionMaisPasParBateau() {
        assertThat(Transport.disponibles(libreville, franceville))
                .containsExactlyInAnyOrder(ModeTransport.ROUTE, ModeTransport.AVION);
    }

    @Test
    void sansChoixDuClient_lModeLeMoinsCherEstRetenu() {
        assertThat(Transport.resoudre(libreville, portGentil, null)).isEqualTo(ModeTransport.BATEAU);
        assertThat(Transport.resoudre(libreville, franceville, null)).isEqualTo(ModeTransport.ROUTE);
    }

    @Test
    void resoudre_refuseUnModeIndisponible() {
        assertThatThrownBy(() -> Transport.resoudre(libreville, portGentil, ModeTransport.ROUTE))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("pas disponible");
    }

    @Test
    void lAvionEstPlusCherEtPlusRapideQueLeBateau() {
        BigDecimal base = new BigDecimal("10000");
        BigDecimal avion = Transport.appliquerCoefficient(base, ModeTransport.AVION);
        BigDecimal bateau = Transport.appliquerCoefficient(base, ModeTransport.BATEAU);

        assertThat(avion).isGreaterThan(bateau);
        assertThat(Transport.dureeEstimeeMinutes(libreville, portGentil, ModeTransport.AVION))
                .isLessThan(Transport.dureeEstimeeMinutes(libreville, portGentil, ModeTransport.BATEAU));
    }
}
