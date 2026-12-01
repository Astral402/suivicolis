package ga.inptic.suivicolis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ga.inptic.suivicolis.dto.ColisRequest;
import ga.inptic.suivicolis.dto.StatutRequest;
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
import org.springframework.security.access.AccessDeniedException;

/** Tests unitaires des regles de gestion R1 (ordre des statuts), R2 (colis livre verrouille) et R3 (tarif). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ColisServiceTest {

    @Mock ColisRepository colisRepository;
    @Mock SuiviColisRepository suiviRepository;
    @Mock ClientRepository clientRepository;
    @Mock AgenceRepository agenceRepository;
    @Mock LivreurRepository livreurRepository;
    @Mock ReclamationRepository reclamationRepository;
    @Mock TarifService tarifService;
    @Mock JournalService journal;

    private ColisService service;

    @BeforeEach
    void preparer() {
        service = new ColisService(colisRepository, suiviRepository, clientRepository, agenceRepository,
                livreurRepository, reclamationRepository, tarifService, journal);
        when(colisRepository.save(any(Colis.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // ---------- outils ----------
    private Agence agence(Long id, String ville) {
        Agence a = new Agence();
        a.setId(id);
        a.setCode("A" + id);
        a.setNom("Agence " + ville);
        a.setVille(ville);
        return a;
    }

    private Client client(Long id) {
        Client c = new Client();
        c.setId(id);
        c.setNom("Nom" + id);
        c.setPrenom("Prenom" + id);
        return c;
    }

    private Colis colis(StatutColis statut) {
        Colis c = new Colis();
        c.setId(1L);
        c.setNumeroSuivi("GAB20261124-ABCDEF");
        c.setStatut(statut);
        c.setAgenceOrigine(agence(1L, "Libreville"));
        c.setAgenceDestination(agence(2L, "Port-Gentil"));
        c.setPoids(new BigDecimal("5"));
        c.setMontant(new BigDecimal("7000"));
        when(colisRepository.findById(1L)).thenReturn(Optional.of(c));
        return c;
    }

    private Livreur livreurLie(Long idUtilisateur) {
        Utilisateur u = new Utilisateur();
        u.setId(idUtilisateur);
        u.setRole(Role.LIVREUR);
        u.setUsername("livreur" + idUtilisateur);
        Livreur l = new Livreur();
        l.setId(5L);
        l.setMatricule("LIV-005");
        l.setUtilisateur(u);
        return l;
    }

    private StatutRequest vers(StatutColis statut) {
        return new StatutRequest(statut, null, "Jean Mba", null);
    }

    // ---------- enregistrement (F1, F2, F3, R3) ----------
    @Test
    void enregistrer_calculeLeMontantEtGenereUnNumeroDeSuivi() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client(1L)));
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client(2L)));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence(1L, "Libreville")));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence(2L, "Port-Gentil")));
        when(tarifService.calculerMontant(2L, new BigDecimal("12"))).thenReturn(new BigDecimal("14000"));

        Colis resultat = service.enregistrer(new ColisRequest(1L, 2L, 1L, 2L, new BigDecimal("12"), "Pieces", null), "agent1");

        assertThat(resultat.getNumeroSuivi()).startsWith("GAB").hasSize(18);
        assertThat(resultat.getMontant()).isEqualByComparingTo("14000");
        assertThat(resultat.getStatut()).isEqualTo(StatutColis.ENREGISTRE);
        verify(suiviRepository).save(any(SuiviColis.class));
    }

    @Test
    void enregistrer_memeAgenceEstUneLivraisonLocaleEnScooter() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client(1L)));
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client(2L)));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence(1L, "Libreville")));
        when(tarifService.calculerMontant(1L, new BigDecimal("3"))).thenReturn(new BigDecimal("2000"));

        Colis resultat = service.enregistrer(new ColisRequest(1L, 2L, 1L, 1L, new BigDecimal("3"), null, null), "agent1");

        assertThat(resultat.getModeTransport()).isEqualTo(ModeTransport.SCOOTER);
        assertThat(resultat.getMontant()).isEqualByComparingTo("1000");
    }

    @Test
    void enregistrer_refuseUnModeDeTransportIndisponible() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client(1L)));
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client(2L)));
        Agence libreville = agence(1L, "Libreville");
        Agence portGentil = agence(2L, "Port-Gentil");
        portGentil.setRoutier(false);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(libreville));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(portGentil));

        assertThatThrownBy(() -> service.enregistrer(
                new ColisRequest(1L, 2L, 1L, 2L, new BigDecimal("3"), null, ModeTransport.ROUTE), "agent1"))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("pas disponible");
        verify(colisRepository, never()).save(any(Colis.class));
    }

    @Test
    void enregistrer_appliqueLeCoefficientDuModeAvion() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client(1L)));
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client(2L)));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence(1L, "Libreville")));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence(2L, "Port-Gentil")));
        when(tarifService.calculerMontant(2L, new BigDecimal("3"))).thenReturn(new BigDecimal("3500"));

        Colis resultat = service.enregistrer(
                new ColisRequest(1L, 2L, 1L, 2L, new BigDecimal("3"), null, ModeTransport.AVION), "agent1");

        assertThat(resultat.getModeTransport()).isEqualTo(ModeTransport.AVION);
        assertThat(resultat.getMontant()).isEqualByComparingTo("7000");
    }

    // ---------- statuts (F4, R1, R2) ----------
    @Test
    void changerStatut_accepteLaTransitionSuivante() {
        Colis c = colis(StatutColis.ENREGISTRE);

        Colis resultat = service.changerStatut(1L, vers(StatutColis.EN_TRANSIT), null);

        assertThat(resultat.getStatut()).isEqualTo(StatutColis.EN_TRANSIT);
        verify(suiviRepository).save(any(SuiviColis.class));
    }

    @Test
    void changerStatut_refuseUnSautDeStatut() {
        colis(StatutColis.ENREGISTRE);

        assertThatThrownBy(() -> service.changerStatut(1L, vers(StatutColis.LIVRE), null))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("Transition interdite");
    }

    @Test
    void changerStatut_refuseUnRetourEnArriere() {
        colis(StatutColis.ARRIVE);

        assertThatThrownBy(() -> service.changerStatut(1L, vers(StatutColis.EN_TRANSIT), null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void changerStatut_refuseTouteModificationSurUnColisLivre() {
        colis(StatutColis.LIVRE);

        assertThatThrownBy(() -> service.changerStatut(1L, vers(StatutColis.LIVRE), null))
                .isInstanceOf(ConflitException.class)
                .hasMessageContaining("verrouillé");
    }

    @Test
    void changerStatut_livraisonImpossibleSansLivreurAffecte() {
        colis(StatutColis.ARRIVE);

        assertThatThrownBy(() -> service.changerStatut(1L, vers(StatutColis.LIVRE), null))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("livreur");
    }

    @Test
    void changerStatut_livraisonEnregistreLeReceptionnaireEtLaDate() {
        Colis c = colis(StatutColis.ARRIVE);
        c.setLivreur(livreurLie(10L));

        Colis resultat = service.changerStatut(1L, vers(StatutColis.LIVRE), null);

        assertThat(resultat.getStatut()).isEqualTo(StatutColis.LIVRE);
        assertThat(resultat.getNomReceptionnaire()).isEqualTo("Jean Mba");
        assertThat(resultat.getDateLivraison()).isNotNull();
        assertThat(resultat.getDateReception()).isNotNull();
    }

    @Test
    void changerStatut_unLivreurNeToucheQueSesPropresColis() {
        Colis c = colis(StatutColis.ENREGISTRE);
        c.setLivreur(livreurLie(11L));
        Utilisateur autreLivreur = new Utilisateur();
        autreLivreur.setId(10L);
        autreLivreur.setRole(Role.LIVREUR);
        autreLivreur.setUsername("livreur10");

        assertThatThrownBy(() -> service.changerStatut(1L, vers(StatutColis.EN_TRANSIT), autreLivreur))
                .isInstanceOf(AccessDeniedException.class);
    }

    // ---------- suppression / modification ----------
    @Test
    void supprimer_refuseUnColisDejaExpedie() {
        colis(StatutColis.EN_TRANSIT);

        assertThatThrownBy(() -> service.supprimer(1L)).isInstanceOf(RegleMetierException.class);
        verify(colisRepository, never()).delete(any(Colis.class));
    }

    @Test
    void affecterLivreur_refuseUnColisLivre() {
        colis(StatutColis.LIVRE);

        assertThatThrownBy(() -> service.affecterLivreur(1L, 5L)).isInstanceOf(ConflitException.class);
    }
}
