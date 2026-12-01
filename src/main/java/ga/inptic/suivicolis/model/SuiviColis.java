package ga.inptic.suivicolis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "suivi_colis")
public class SuiviColis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "colis_id")
    private Colis colis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutColis statut;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Column(length = 255)
    private String commentaire;

    @ManyToOne
    @JoinColumn(name = "agence_id")
    private Agence agence;

    @Column(length = 50)
    private String auteur;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Colis getColis() { return colis; }
    public void setColis(Colis colis) { this.colis = colis; }

    public StatutColis getStatut() { return statut; }
    public void setStatut(StatutColis statut) { this.statut = statut; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public Agence getAgence() { return agence; }
    public void setAgence(Agence agence) { this.agence = agence; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

}
