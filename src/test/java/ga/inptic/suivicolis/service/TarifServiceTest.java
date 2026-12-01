package ga.inptic.suivicolis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import ga.inptic.suivicolis.dto.TarifRequest;
import ga.inptic.suivicolis.exception.ConflitException;
import ga.inptic.suivicolis.exception.RegleMetierException;
import ga.inptic.suivicolis.model.Agence;
import ga.inptic.suivicolis.model.Tarif;
import ga.inptic.suivicolis.repository.AgenceRepository;
import ga.inptic.suivicolis.repository.TarifRepository;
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
class TarifServiceTest {

    @Mock TarifRepository tarifRepository;
    @Mock AgenceRepository agenceRepository;
    @Mock JournalService journal;

    private TarifService service;

    @BeforeEach
    void preparer() {
        service = new TarifService(tarifRepository, agenceRepository, journal);
    }

    @Test
    void calculerMontant_retourneLeMontantDeLaTrancheApplicable() {
        Tarif t = new Tarif();
        t.setMontant(new BigDecimal("7000"));
        BigDecimal poids = new BigDecimal("12");
        when(tarifRepository.findFirstByDestinationIdAndPoidsMinLessThanAndPoidsMaxGreaterThanEqual(2L, poids, poids))
                .thenReturn(Optional.of(t));

        assertThat(service.calculerMontant(2L, poids)).isEqualByComparingTo("7000");
    }

    @Test
    void calculerMontant_echoueSiAucuneTrancheNeCorrespond() {
        BigDecimal poids = new BigDecimal("500");
        when(tarifRepository.findFirstByDestinationIdAndPoidsMinLessThanAndPoidsMaxGreaterThanEqual(2L, poids, poids))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculerMontant(2L, poids))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("Aucun tarif");
    }

    @Test
    void creer_refuseUnePlageDePoidsIncoherente() {
        TarifRequest req = new TarifRequest(2L, new BigDecimal("10"), new BigDecimal("5"), new BigDecimal("1000"));

        assertThatThrownBy(() -> service.creer(req)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void creer_refuseUneTrancheQuiChevaucheUneAutre() {
        Agence a = new Agence();
        a.setId(2L);
        a.setVille("Port-Gentil");
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(a));
        when(tarifRepository.existeChevauchement(any(), any(), any(), any())).thenReturn(true);
        TarifRequest req = new TarifRequest(2L, new BigDecimal("0"), new BigDecimal("10"), new BigDecimal("1000"));

        assertThatThrownBy(() -> service.creer(req)).isInstanceOf(ConflitException.class);
    }
}
