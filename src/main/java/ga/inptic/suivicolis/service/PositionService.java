package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.exception.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import ga.inptic.suivicolis.util.Geo;
import ga.inptic.suivicolis.util.Transport;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Suivi cartographique : le vehicule affiche depend de l'etape (bateau, avion, route ou scooter pour la livraison finale). */
@Service
public class PositionService {

    private final ColisRepository colisRepository;

    public PositionService(ColisRepository colisRepository) {
        this.colisRepository = colisRepository;
    }

    @Transactional(readOnly = true)
    public PositionPubliqueReponse position(String numeroSuivi) {
        Colis colis = colisRepository.findByNumeroSuivi(numeroSuivi == null ? "" : numeroSuivi.trim().toUpperCase())
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun colis ne correspond à ce numéro de suivi"));

        Agence origine = colis.getAgenceOrigine();
        Agence arrivee = colis.getAgenceDestination();
        Client destinataire = colis.getDestinataire();
        StatutColis statut = colis.getStatut();
        boolean livre = statut == StatutColis.LIVRE;
        boolean local = Transport.memeAgence(origine, arrivee);
        ModeTransport mode = colis.getModeTransport() != null ? colis.getModeTransport()
                : (local ? ModeTransport.SCOOTER : ModeTransport.ROUTE);

        PointCarte pOrigine = point("Agence de " + origine.getVille(), origine.getLatitude(), origine.getLongitude(), null);
        PointCarte pArrivee = local ? null
                : point("Agence de " + arrivee.getVille(), arrivee.getLatitude(), arrivee.getLongitude(), null);
        PointCarte pDestination = point("Lieu de livraison"
                        + (destinataire.getQuartier() != null && !destinataire.getQuartier().isBlank() ? " (" + destinataire.getQuartier() + ")" : ""),
                destinataire.getLatitude(), destinataire.getLongitude(), null);
        if (pDestination == null) {
            pDestination = point("Agence de " + arrivee.getVille(), arrivee.getLatitude(), arrivee.getLongitude(), null);
        }

        // Etape en cours : traversee entre agences (mode choisi) ou livraison finale en scooter
        boolean traversee = !local && (statut == StatutColis.ENREGISTRE || statut == StatutColis.EN_TRANSIT);
        ModeTransport vehicule = traversee ? mode : ModeTransport.SCOOTER;
        PointCarte depart = traversee || local || pArrivee == null ? pOrigine : pArrivee;
        PointCarte cible = traversee ? (pArrivee != null ? pArrivee : pDestination) : pDestination;

        PointCarte livreur = null;
        Livreur l = colis.getLivreur();
        if (!livre && statut != StatutColis.ENREGISTRE && l != null) {
            livreur = point("Livreur", l.getLatitude(), l.getLongitude(), l.getPositionMiseAJour());
        }

        int retard = colis.getRetardMinutes() == null ? 0 : colis.getRetardMinutes();
        Double distance = null;
        Long eta = null;
        if (livre) {
            distance = 0.0;
            eta = 0L;
        } else if (cible != null) {
            PointCarte source = livreur != null ? livreur : depart;
            if (source != null) {
                double km = Geo.distanceKm(source.latitude(), source.longitude(), cible.latitude(), cible.longitude());
                distance = arrondir(km);
                double minutes = km * vehicule.getCoefficientRoute() / vehicule.getVitesseKmh() * 60.0;
                if (livreur == null) {
                    minutes += vehicule.getAttenteMinutes();
                }
                if (traversee && pArrivee != null && pDestination != null) {
                    minutes += Geo.distanceKm(pArrivee.latitude(), pArrivee.longitude(),
                            pDestination.latitude(), pDestination.longitude())
                            * ModeTransport.SCOOTER.getCoefficientRoute() / ModeTransport.SCOOTER.getVitesseKmh() * 60.0;
                }
                eta = Math.round(minutes) + retard;
            }
        }

        return new PositionPubliqueReponse(colis.getNumeroSuivi(), statut, statut.getLibelle(), pOrigine, pArrivee,
                pDestination, livre ? null : cible, livreur, distance, eta, retard, colis.getIncident(),
                message(statut, local, vehicule, livreur != null), mode.name(), mode.getLibelle(),
                vehicule.name(), vehicule.getLibelle());
    }

    private String message(StatutColis statut, boolean local, ModeTransport vehicule, boolean positionLivreur) {
        return switch (statut) {
            case ENREGISTRE -> "Colis enregistré, en attente d'expédition.";
            case EN_TRANSIT -> local
                    ? (positionLivreur ? "Livraison en cours en scooter : suivez le livreur sur la carte."
                            : "Livraison locale en préparation.")
                    : "Colis en route entre les agences (" + vehicule.getLibelle() + ")"
                            + (positionLivreur ? " : suivez-le sur la carte." : ".");
            case ARRIVE -> positionLivreur
                    ? "Colis arrivé à l'agence, livraison en cours en scooter : suivez le livreur sur la carte."
                    : "Colis arrivé à l'agence de destination, livraison bientôt programmée.";
            case LIVRE -> "Colis livré.";
        };
    }

    private PointCarte point(String libelle, Double latitude, Double longitude, LocalDateTime misAJour) {
        if (latitude == null || longitude == null) {
            return null;
        }
        return new PointCarte(libelle, latitude, longitude, misAJour);
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
