package ga.inptic.suivicolis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tarif")
public class Tarif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destination_id")
    private Agence destination;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal poidsMin;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal poidsMax;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Agence getDestination() { return destination; }
    public void setDestination(Agence destination) { this.destination = destination; }

    public BigDecimal getPoidsMin() { return poidsMin; }
    public void setPoidsMin(BigDecimal poidsMin) { this.poidsMin = poidsMin; }

    public BigDecimal getPoidsMax() { return poidsMax; }
    public void setPoidsMax(BigDecimal poidsMax) { this.poidsMax = poidsMax; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

}
