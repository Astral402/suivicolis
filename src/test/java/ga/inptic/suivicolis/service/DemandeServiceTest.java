package ga.inptic.suivicolis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ga.inptic.suivicolis.dto.ColisRequest;
import ga.inptic.suivicolis.dto.DemandeRequest;
import ga.inptic.suivicolis.exception.ConflitException;
import ga.inptic.suivicolis.exception.RegleMetierException;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import java.math.BigDecimal;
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
class DemandeServiceTest {

    @Mock DemandeEnvoiRepository demandeRepository;
    @Mock ClientRepository clientRepository;
    @Mock AgenceRepository agenceRepository;
    @Mock ColisService colisService;
    @Mock TarifService tarifService;
    @Mock JournalService journal;

    private DemandeService service;

    @BeforeEach
    void preparer() {
        service = new DemandeService(demandeRepository, clientRepository, agenceRepository, colisService,
                tarifService, journal);
        when(demandeRepository.save(any(DemandeEnvoi.class))).thenAnswer(inv -> inv.getArgument(0));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> {
            Client c = inv.getArgument(0);
            if (c.getId() == null) {
                c.setId(99L);
            }
            return c;
        });
    }

    private Agence agence(Long id, String ville) {
        Agence a = new Agence();
        a.setId(id);
        a.setVille(ville);
        return a;
    }

    private DemandeEnvoi demande(StatutDemande statut) {
        Client expediteur = new Client();
        expediteur.setId(1L);
        DemandeEnvoi d = new DemandeEnvoi();
        d.setId(7L);
        d.setClient(expediteur);
        d.setAgenceOrigine(agence(1L, "Libreville"));
        d.setAgenceDestination(agence(2L, "Port-Gentil"));
        d.setDestinataireNom("Essono");
        d.setDestinatairePrenom("Carine");
        d.setDestinataireTelephone("077999999");
        d.setDestinataireAdresse("Centre-ville");
        d.setDestinataireLatitude(-0.72);
        d.setDestinataireLongitude(8.78);
        d.setPoidsEstime(new BigDecimal("4"));
        d.setStatut(statut);
        when(demandeRepository.findById(7L)).thenReturn(Optional.of(d));
        return d;
    }

    @Test
    void accepter_enregistreLeColisEtLeLieALaDemande() {
        DemandeEnvoi d = demande(StatutDemande.EN_ATTENTE);
        Colis colis = new Colis();
        colis.setNumeroSuivi("GAB20261125-ABCDEF");
        when(clientRepository.findFirstByTelephone("077999999")).thenReturn(Optional.empty());
        when(colisService.enregistrer(any(ColisRequest.class), eq("agent1"))).thenReturn(colis);

        DemandeEnvoi resultat = service.accepter(7L, null, "agent1");

        assertThat(resultat.getStatut()).isEqualTo(StatutDemande.ACCEPTEE);
        assertThat(resultat.getColis()).isSameAs(colis);
        assertThat(resultat.getTraitePar()).isEqualTo("agent1");
        verify(colisService).enregistrer(any(ColisRequest.class), eq("agent1"));
    }

    @Test
    void accepter_refuseUneDemandeDejaTraitee() {
        demande(StatutDemande.ACCEPTEE);

        assertThatThrownBy(() -> service.accepter(7L, null, "agent1")).isInstanceOf(ConflitException.class);
    }

    @Test
    void refuser_exigeUnMotif() {
        demande(StatutDemande.EN_ATTENTE);

        assertThatThrownBy(() -> service.refuser(7L, "  ", "agent1")).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refuser_enregistreLeMotifEtLeStatut() {
        demande(StatutDemande.EN_ATTENTE);

        DemandeEnvoi resultat = service.refuser(7L, "Colis interdit", "agent1");

        assertThat(resultat.getStatut()).isEqualTo(StatutDemande.REFUSEE);
        assertThat(resultat.getMotifRefus()).isEqualTo("Colis interdit");
    }

    @Test
    void creer_refuseUnModeDeTransportIndisponible() {
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence(1L, "Libreville")));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence(2L, "Port-Gentil")));
        Client client = new Client();
        client.setId(1L);
        DemandeRequest req = new DemandeRequest(1L, 2L, "Essono", "Carine", "077999999", "Centre-ville",
                -0.72, 8.78, new BigDecimal("4"), null, ModeTransport.BATEAU);

        assertThatThrownBy(() -> service.creer(client, req))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("pas disponible");
    }

    @Test
    void creer_memeAgenceChoisitLeScooterEtDivisePrixParDeux() {
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence(1L, "Libreville")));
        when(tarifService.calculerMontant(1L, new BigDecimal("4"))).thenReturn(new BigDecimal("2000"));
        Client client = new Client();
        client.setId(1L);
        DemandeRequest req = new DemandeRequest(1L, 1L, "Essono", "Carine", "077999999", "Akanda",
                0.53, 9.35, new BigDecimal("4"), null, null);

        DemandeEnvoi d = service.creer(client, req);

        assertThat(d.getModeTransport()).isEqualTo(ModeTransport.SCOOTER);
        assertThat(d.getMontantEstime()).isEqualByComparingTo("1000");
        assertThat(d.getStatut()).isEqualTo(StatutDemande.EN_ATTENTE);
    }
}
