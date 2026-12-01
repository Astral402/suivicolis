package ga.inptic.suivicolis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "agence")
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le code de l'agence est obligatoire")
    @Size(max = 10, message = "Le code ne doit pas dépasser 10 caractères")
    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @NotBlank(message = "Le nom de l'agence est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 80, message = "La ville ne doit pas dépasser 80 caractères")
    @Column(nullable = false, length = 80)
    private String ville;

    private Double latitude;

    private Double longitude;

    @Column(nullable = false)
    private Boolean routier = true;

    @Column(nullable = false)
    private Boolean portuaire = false;

    @Column(nullable = false)
    private Boolean aeroport = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Boolean getRoutier() { return routier; }
    public void setRoutier(Boolean routier) { this.routier = routier; }

    public Boolean getPortuaire() { return portuaire; }
    public void setPortuaire(Boolean portuaire) { this.portuaire = portuaire; }

    public Boolean getAeroport() { return aeroport; }
    public void setAeroport(Boolean aeroport) { this.aeroport = aeroport; }

}
