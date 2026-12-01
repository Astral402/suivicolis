package ga.inptic.suivicolis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ga.inptic.suivicolis.dto.IncidentRequest;
import ga.inptic.suivicolis.exception.ConflitException;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ColisIncidentTest {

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

    private Colis colis(StatutColis statut, Long idUtilisateurLivreur) {
        Utilisateur u = new Utilisateur();
        u.setId(idUtilisateurLivreur);
        Livreur l = new Livreur();
        l.setId(5L);
        l.setUtilisateur(u);
        Colis c = new Colis();
        c.setId(1L);
        c.setNumeroSuivi("GAB20261125-ABCDEF");
        c.setStatut(statut);
        c.setLivreur(l);
        when(colisRepository.findById(1L)).thenReturn(Optional.of(c));
        return c;
    }

    private Utilisateur livreur(Long id) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setRole(Role.LIVREUR);
        u.setUsername("livreur" + id);
        return u;
    }

    @Test
    void signalerIncident_enregistreLeMotifLeRetardEtUneEtapeDHistorique() {
        colis(StatutColis.ARRIVE, 10L);

        Colis resultat = service.signalerIncident(1L, new IncidentRequest("Embouteillage", 25), livreur(10L));

        assertThat(resultat.getIncident()).isEqualTo("Embouteillage");
        assertThat(resultat.getRetardMinutes()).isEqualTo(25);
        assertThat(resultat.getDateIncident()).isNotNull();
        verify(suiviRepository).save(any(SuiviColis.class));
    }

    @Test
    void signalerIncident_refuseUnColisLivre() {
        colis(StatutColis.LIVRE, 10L);

        assertThatThrownBy(() -> service.signalerIncident(1L, new IncidentRequest("Panne", 10), livreur(10L)))
                .isInstanceOf(ConflitException.class);
    }

    @Test
    void signalerIncident_refuseUnLivreurQuiNEstPasAffecte() {
        colis(StatutColis.ARRIVE, 11L);

        assertThatThrownBy(() -> service.signalerIncident(1L, new IncidentRequest("Panne", 10), livreur(10L)))
                .isInstanceOf(AccessDeniedException.class);
    }
}
