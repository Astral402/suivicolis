package ga.inptic.suivicolis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "demande_envoi")
public class DemandeEnvoi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agence_origine_id")
    private Agence agenceOrigine;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agence_destination_id")
    private Agence agenceDestination;

    @Column(nullable = false, length = 60)
    private String destinataireNom;

    @Column(nullable = false, length = 60)
    private String destinatairePrenom;

    @Column(nullable = false, length = 20)
    private String destinataireTelephone;

    @Column(nullable = false, length = 200)
    private String destinataireAdresse;

    @Column(nullable = false)
    private Double destinataireLatitude;

    @Column(nullable = false)
    private Double destinataireLongitude;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal poidsEstime;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantEstime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDemande statut;

    @Column(length = 255)
    private String motifRefus;

    @JsonIgnoreProperties({"livreur", "expediteur", "destinataire"})
    @ManyToOne
    @JoinColumn(name = "colis_id")
    private Colis colis;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    private LocalDateTime dateTraitement;

    @Column(length = 50)
    private String traitePar;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ModeTransport modeTransport;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Agence getAgenceOrigine() { return agenceOrigine; }
    public void setAgenceOrigine(Agence agenceOrigine) { this.agenceOrigine = agenceOrigine; }

    public Agence getAgenceDestination() { return agenceDestination; }
    public void setAgenceDestination(Agence agenceDestination) { this.agenceDestination = agenceDestination; }

    public String getDestinataireNom() { return destinataireNom; }
    public void setDestinataireNom(String destinataireNom) { this.destinataireNom = destinataireNom; }

    public String getDestinatairePrenom() { return destinatairePrenom; }
    public void setDestinatairePrenom(String destinatairePrenom) { this.destinatairePrenom = destinatairePrenom; }

    public String getDestinataireTelephone() { return destinataireTelephone; }
    public void setDestinataireTelephone(String destinataireTelephone) { this.destinataireTelephone = destinataireTelephone; }

    public String getDestinataireAdresse() { return destinataireAdresse; }
    public void setDestinataireAdresse(String destinataireAdresse) { this.destinataireAdresse = destinataireAdresse; }

    public Double getDestinataireLatitude() { return destinataireLatitude; }
    public void setDestinataireLatitude(Double destinataireLatitude) { this.destinataireLatitude = destinataireLatitude; }

    public Double getDestinataireLongitude() { return destinataireLongitude; }
    public void setDestinataireLongitude(Double destinataireLongitude) { this.destinataireLongitude = destinataireLongitude; }

    public BigDecimal getPoidsEstime() { return poidsEstime; }
    public void setPoidsEstime(BigDecimal poidsEstime) { this.poidsEstime = poidsEstime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getMontantEstime() { return montantEstime; }
    public void setMontantEstime(BigDecimal montantEstime) { this.montantEstime = montantEstime; }

    public StatutDemande getStatut() { return statut; }
    public void setStatut(StatutDemande statut) { this.statut = statut; }

    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String motifRefus) { this.motifRefus = motifRefus; }

    public Colis getColis() { return colis; }
    public void setColis(Colis colis) { this.colis = colis; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateTraitement() { return dateTraitement; }
    public void setDateTraitement(LocalDateTime dateTraitement) { this.dateTraitement = dateTraitement; }

    public String getTraitePar() { return traitePar; }
    public void setTraitePar(String traitePar) { this.traitePar = traitePar; }

    public ModeTransport getModeTransport() { return modeTransport; }
    public void setModeTransport(ModeTransport modeTransport) { this.modeTransport = modeTransport; }

}
