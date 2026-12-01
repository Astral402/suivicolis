package ga.inptic.suivicolis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ga.inptic.suivicolis.dto.LivreurRequest;
import ga.inptic.suivicolis.dto.PersonnelReponse;
import ga.inptic.suivicolis.dto.PersonnelRequest;
import ga.inptic.suivicolis.dto.UtilisateurRequest;
import ga.inptic.suivicolis.exception.RegleMetierException;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PersonnelServiceTest {

    @Mock UtilisateurService utilisateurService;
    @Mock LivreurService livreurService;
    @Mock LivreurRepository livreurRepository;
    @Mock UtilisateurRepository utilisateurRepository;

    private PersonnelService service;

    @BeforeEach
    void preparer() {
        service = new PersonnelService(utilisateurService, livreurService, livreurRepository, utilisateurRepository);
    }

    private Utilisateur compte(Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(10L);
        u.setUsername("brice");
        u.setNomComplet("Brice Nzamba");
        u.setRole(role);
        u.setActif(true);
        return u;
    }

    @Test
    void creer_unLivreurCreeLeCompteEtLaFicheRattachee() {
        Livreur fiche = new Livreur();
        fiche.setId(3L);
        fiche.setMatricule("LIV-001");
        fiche.setTelephone("077010101");
        when(utilisateurService.creer(any(UtilisateurRequest.class))).thenReturn(compte(Role.LIVREUR));
        when(livreurService.creer(any(LivreurRequest.class))).thenReturn(fiche);

        PersonnelReponse r = service.creer(new PersonnelRequest("brice", "Motdepasse1", "Nzamba", "Brice",
                Role.LIVREUR, "077010101", null, 1L));

        ArgumentCaptor<LivreurRequest> captor = ArgumentCaptor.forClass(LivreurRequest.class);
        verify(livreurService).creer(captor.capture());
        assertThat(captor.getValue().utilisateurId()).isEqualTo(10L);
        assertThat(captor.getValue().matricule()).isEqualTo("LIV-001");
        assertThat(r.livreurId()).isEqualTo(3L);
        assertThat(r.role()).isEqualTo(Role.LIVREUR);
    }

    @Test
    void creer_unAgentNaPasDeFicheLivreur() {
        when(utilisateurService.creer(any(UtilisateurRequest.class))).thenReturn(compte(Role.AGENT));

        PersonnelReponse r = service.creer(new PersonnelRequest("agent2", "Motdepasse1", "Essono", "Carine",
                Role.AGENT, null, null, null));

        verify(livreurService, never()).creer(any(LivreurRequest.class));
        assertThat(r.livreurId()).isNull();
    }

    @Test
    void creer_refuseLeRoleClient() {
        assertThatThrownBy(() -> service.creer(new PersonnelRequest("client9", "Motdepasse1", "Mba", "Jean",
                Role.CLIENT, null, null, null))).isInstanceOf(RegleMetierException.class);
        verify(utilisateurService, never()).creer(any(UtilisateurRequest.class));
    }

    @Test
    void creer_exigeLeTelephoneDuLivreur() {
        assertThatThrownBy(() -> service.creer(new PersonnelRequest("brice", "Motdepasse1", "Nzamba", "Brice",
                Role.LIVREUR, " ", null, null)))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("téléphone");
    }
}
