package ga.inptic.suivicolis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "colis")
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numeroSuivi;

    @ManyToOne(optional = false)
    @JoinColumn(name = "expediteur_id")
    private Client expediteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinataire_id")
    private Client destinataire;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agence_origine_id")
    private Agence agenceOrigine;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agence_destination_id")
    private Agence agenceDestination;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal poids;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutColis statut;

    @ManyToOne
    @JoinColumn(name = "livreur_id")
    private Livreur livreur;

    @Column(nullable = false)
    private LocalDateTime dateEnregistrement;

    private LocalDateTime dateLivraison;

    @Column(length = 100)
    private String nomReceptionnaire;

    private LocalDateTime dateReception;

    @Column(length = 50)
    private String enregistrePar;

    @Column(nullable = false)
    private Integer retardMinutes = 0;

    @Column(length = 255)
    private String incident;

    private LocalDateTime dateIncident;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ModeTransport modeTransport;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroSuivi() { return numeroSuivi; }
    public void setNumeroSuivi(String numeroSuivi) { this.numeroSuivi = numeroSuivi; }

    public Client getExpediteur() { return expediteur; }
    public void setExpediteur(Client expediteur) { this.expediteur = expediteur; }

    public Client getDestinataire() { return destinataire; }
    public void setDestinataire(Client destinataire) { this.destinataire = destinataire; }

    public Agence getAgenceOrigine() { return agenceOrigine; }
    public void setAgenceOrigine(Agence agenceOrigine) { this.agenceOrigine = agenceOrigine; }

    public Agence getAgenceDestination() { return agenceDestination; }
    public void setAgenceDestination(Agence agenceDestination) { this.agenceDestination = agenceDestination; }

    public BigDecimal getPoids() { return poids; }
    public void setPoids(BigDecimal poids) { this.poids = poids; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public StatutColis getStatut() { return statut; }
    public void setStatut(StatutColis statut) { this.statut = statut; }

    public Livreur getLivreur() { return livreur; }
    public void setLivreur(Livreur livreur) { this.livreur = livreur; }

    public LocalDateTime getDateEnregistrement() { return dateEnregistrement; }
    public void setDateEnregistrement(LocalDateTime dateEnregistrement) { this.dateEnregistrement = dateEnregistrement; }

    public LocalDateTime getDateLivraison() { return dateLivraison; }
    public void setDateLivraison(LocalDateTime dateLivraison) { this.dateLivraison = dateLivraison; }

    public String getNomReceptionnaire() { return nomReceptionnaire; }
    public void setNomReceptionnaire(String nomReceptionnaire) { this.nomReceptionnaire = nomReceptionnaire; }

    public LocalDateTime getDateReception() { return dateReception; }
    public void setDateReception(LocalDateTime dateReception) { this.dateReception = dateReception; }

    public String getEnregistrePar() { return enregistrePar; }
    public void setEnregistrePar(String enregistrePar) { this.enregistrePar = enregistrePar; }

    public Integer getRetardMinutes() { return retardMinutes; }
    public void setRetardMinutes(Integer retardMinutes) { this.retardMinutes = retardMinutes; }

    public String getIncident() { return incident; }
    public void setIncident(String incident) { this.incident = incident; }

    public LocalDateTime getDateIncident() { return dateIncident; }
    public void setDateIncident(LocalDateTime dateIncident) { this.dateIncident = dateIncident; }

    public ModeTransport getModeTransport() { return modeTransport; }
    public void setModeTransport(ModeTransport modeTransport) { this.modeTransport = modeTransport; }

}
