package ga.inptic.suivicolis.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StatutColisTest {

    @Test
    void lOrdreDesStatutsEstStrict() {
        assertThat(StatutColis.ENREGISTRE.suivant()).isEqualTo(StatutColis.EN_TRANSIT);
        assertThat(StatutColis.EN_TRANSIT.suivant()).isEqualTo(StatutColis.ARRIVE);
        assertThat(StatutColis.ARRIVE.suivant()).isEqualTo(StatutColis.LIVRE);
    }

    @Test
    void leStatutLivreEstTerminal() {
        assertThat(StatutColis.LIVRE.suivant()).isNull();
    }
}
