package ga.inptic.suivicolis.dto;

import ga.inptic.suivicolis.model.ModeTransport;
import java.math.BigDecimal;

public record OffreTransport(ModeTransport mode, String libelle, BigDecimal montant, Long dureeEstimeeMinutes, boolean moinsCher) {
}
