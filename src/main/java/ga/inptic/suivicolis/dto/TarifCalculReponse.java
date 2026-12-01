package ga.inptic.suivicolis.dto;

import java.math.BigDecimal;

public record TarifCalculReponse(String destination, BigDecimal poidsKg, BigDecimal montant) {
}
