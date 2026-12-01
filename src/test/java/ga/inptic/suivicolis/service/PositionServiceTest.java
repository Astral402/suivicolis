package ga.inptic.suivicolis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import ga.inptic.suivicolis.dto.PositionPubliqueReponse;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.ColisRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PositionServiceTest {

    @Mock ColisRepository colisRepository;

    private PositionService service;

    @BeforeEach
    void preparer() {
        service = new PositionService(colisRepository);
    }

    private Colis colis(StatutColis statut, boolean avecPositionLivreur) {
        Agence origine = new Agence();
        origine.setId(1L);
        origine.setVille("Libreville");
        origine.setLatitude(0.3901);
        origine.setLongitude(9.4544);
        Agence arrivee = new Agence();
        arrivee.setId(2L);
        arrivee.setVille("Port-Gentil");
        arrivee.setLatitude(-0.7193);
        arrivee.setLongitude(8.7815);
        Client destinataire = new Client();
        destinataire.setLatitude(0.5330);
        destinataire.setLongitude(9.3560);
        Livreur livreur = new Livreur();
        if (avecPositionLivreur) {
            livreur.setLatitude(0.4000);
            livreur.setLongitude(9.4400);
        }
        Colis c = new Colis();
        c.setId(1L);
        c.setNumeroSuivi("GAB20261125-ABCDEF");
        c.setStatut(statut);
        c.setAgenceOrigine(origine);
        c.setAgenceDestination(arrivee);
        c.setDestinataire(destinataire);
        c.setLivreur(livreur);
        c.setRetardMinutes(0);
        when(colisRepository.findByNumeroSuivi("GAB20261125-ABCDEF")).thenReturn(Optional.of(c));
        return c;
    }

    @Test
    void position_calculeLaDistanceEtLeDelaiDepuisLeLivreur() {
        colis(StatutColis.ARRIVE, true);

        PositionPubliqueReponse p = service.position("gab20261125-abcdef");

        assertThat(p.livreur()).isNotNull();
        assertThat(p.destination()).isNotNull();
        assertThat(p.distanceRestanteKm()).isGreaterThan(0.0);
        assertThat(p.etaMinutes()).isGreaterThan(0L);
    }

    @Test
    void position_ajouteLeRetardSignaleParLeLivreur() {
        Colis c = colis(StatutColis.ARRIVE, true);
        long sansRetard = service.position("GAB20261125-ABCDEF").etaMinutes();

        c.setRetardMinutes(20);
        c.setIncident("Embouteillage");
        PositionPubliqueReponse p = service.position("GAB20261125-ABCDEF");

        assertThat(p.etaMinutes()).isEqualTo(sansRetard + 20);
        assertThat(p.incident()).isEqualTo("Embouteillage");
    }

    @Test
    void position_unColisLivreEstADistanceNulle() {
        colis(StatutColis.LIVRE, true);

        PositionPubliqueReponse p = service.position("GAB20261125-ABCDEF");

        assertThat(p.distanceRestanteKm()).isZero();
        assertThat(p.etaMinutes()).isZero();
        assertThat(p.livreur()).isNull();
    }

    @Test
    void position_sansPositionDuLivreurPartDeLAgence() {
        colis(StatutColis.EN_TRANSIT, false);

        PositionPubliqueReponse p = service.position("GAB20261125-ABCDEF");

        assertThat(p.livreur()).isNull();
        assertThat(p.distanceRestanteKm()).isNotNull().isGreaterThan(0.0);
    }
}
