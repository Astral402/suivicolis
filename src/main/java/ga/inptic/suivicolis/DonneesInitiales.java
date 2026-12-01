package ga.inptic.suivicolis;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import ga.inptic.suivicolis.service.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Charge un jeu de donnees de demonstration au premier demarrage (base vide).
 * Comptes de test : admin / Admin@2026, agent1 / Agent@2026, livreur1 et livreur2 / Livreur@2026, client1 / Client@2026.
 * Les coordonnees GPS sont approximatives (a ajuster : PUT /api/agences/{id}).
 */
@Component
public class DonneesInitiales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesInitiales.class);

    private final UtilisateurRepository utilisateurRepository;
    private final AgenceRepository agenceRepository;
    private final TarifRepository tarifRepository;
    private final ClientRepository clientRepository;
    private final LivreurRepository livreurRepository;
    private final ColisRepository colisRepository;
    private final PasswordEncoder passwordEncoder;
    private final ColisService colisService;
    private final ReclamationService reclamationService;
    private final DemandeService demandeService;

    public DonneesInitiales(UtilisateurRepository utilisateurRepository, AgenceRepository agenceRepository,
                            TarifRepository tarifRepository, ClientRepository clientRepository,
                            LivreurRepository livreurRepository, ColisRepository colisRepository,
                            PasswordEncoder passwordEncoder, ColisService colisService,
                            ReclamationService reclamationService, DemandeService demandeService) {
        this.utilisateurRepository = utilisateurRepository;
        this.agenceRepository = agenceRepository;
        this.tarifRepository = tarifRepository;
        this.clientRepository = clientRepository;
        this.livreurRepository = livreurRepository;
        this.colisRepository = colisRepository;
        this.passwordEncoder = passwordEncoder;
        this.colisService = colisService;
        this.reclamationService = reclamationService;
        this.demandeService = demandeService;
    }

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }
        LOG.info("Base vide : chargement des donnees de demonstration");

        // --- Agences (coordonnees approximatives) ---
        // accès : route, port, aéroport (Port-Gentil n'est pas reliée à Libreville par la route)
        Agence lbv = agence("LBV", "Agence Centrale Libreville", "Libreville", 0.3901, 9.4544, true, true, true);
        Agence pog = agence("POG", "Agence Port-Gentil", "Port-Gentil", -0.7193, 8.7815, false, true, true);
        Agence fcv = agence("FCV", "Agence Franceville", "Franceville", -1.6333, 13.5833, true, false, true);
        Agence oye = agence("OYE", "Agence Oyem", "Oyem", 1.5993, 11.5793, true, false, true);
        Agence lbn = agence("LBN", "Agence Lambaréné", "Lambaréné", -0.7001, 10.2406, true, true, true);

        // --- Grille tarifaire : tranches de poids (kg) x destination (FCFA) ---
        double[][] tranches = {{0, 5}, {5, 20}, {20, 50}, {50, 200}};
        tarifs(lbv, tranches, new int[] {2000, 4000, 8000, 20000});
        tarifs(pog, tranches, new int[] {3500, 7000, 14000, 35000});
        tarifs(fcv, tranches, new int[] {5000, 10000, 20000, 50000});
        tarifs(oye, tranches, new int[] {4500, 9000, 18000, 45000});
        tarifs(lbn, tranches, new int[] {3000, 6000, 12000, 30000});

        // --- Comptes ---
        utilisateur("admin", "Admin@2026", "Administrateur Système", Role.ADMIN);
        utilisateur("agent1", "Agent@2026", "Agent Guichet Libreville", Role.AGENT);
        Utilisateur uLiv1 = utilisateur("livreur1", "Livreur@2026", "Brice Nzamba", Role.LIVREUR);
        Utilisateur uLiv2 = utilisateur("livreur2", "Livreur@2026", "Sylvie Mintsa", Role.LIVREUR);
        Utilisateur uClient1 = utilisateur("client1", "Client@2026", "Pierre Ndong", Role.CLIENT);

        Livreur liv1 = livreur("LIV-001", "Nzamba", "Brice", "077010101", lbv, uLiv1);
        Livreur liv2 = livreur("LIV-002", "Mintsa", "Sylvie", "066020202", fcv, uLiv2);

        // --- Clients (Pierre possede le compte client1) ---
        Client pierre = client("Ndong", "Pierre", "077111111", "pierre.ndong@example.com", "Akanda, Libreville", "Akanda", 0.5330, 9.3560);
        pierre.setUtilisateur(uClient1);
        pierre = clientRepository.save(pierre);
        Client marie = client("Obiang", "Marie", "066222222", "marie.obiang@example.com", "Owendo, Libreville", "Owendo", 0.2900, 9.5000);
        Client arnaud = client("Moussavou", "Arnaud", "074333333", null, "Port-Gentil", "Centre-ville", -0.7300, 8.7900);
        Client estelle = client("Nzé", "Estelle", "062444444", "estelle.nze@example.com", "Franceville", "Potos", -1.6400, 13.5900);
        Client jc = client("Mba", "Jean-Claude", "077555555", null, "Franceville", "Mounana", -1.6300, 13.5700);
        Client prisca = client("Ondo", "Prisca", "066666666", "prisca.ondo@example.com", "Oyem", "Centre-ville", 1.5990, 11.5800);

        // --- Colis a differents statuts (passent par le service : regles et historique respectes) ---
        Colis c1 = colisService.enregistrer(new ColisRequest(pierre.getId(), estelle.getId(), lbv.getId(), fcv.getId(),
                new BigDecimal("3.5"), "Vêtements", ModeTransport.AVION), "agent1");

        Colis c2 = colisService.enregistrer(new ColisRequest(marie.getId(), arnaud.getId(), lbv.getId(), pog.getId(),
                new BigDecimal("12"), "Pièces automobiles", ModeTransport.BATEAU), "agent1");
        colisService.affecterLivreur(c2.getId(), liv1.getId());
        colisService.changerStatut(c2.getId(), new StatutRequest(StatutColis.EN_TRANSIT, null, null, null), null);

        // Colis de demonstration pour la carte : arrive a l'agence de Libreville, a livrer a Pierre (Akanda)
        Colis c3 = colisService.enregistrer(new ColisRequest(arnaud.getId(), pierre.getId(), pog.getId(), lbv.getId(),
                new BigDecimal("1.2"), "Documents administratifs", null), "agent1");
        colisService.affecterLivreur(c3.getId(), liv1.getId());
        colisService.changerStatut(c3.getId(), new StatutRequest(StatutColis.EN_TRANSIT, null, null, null), null);
        colisService.changerStatut(c3.getId(), new StatutRequest(StatutColis.ARRIVE, null, null, null), null);

        Colis c4 = colisService.enregistrer(new ColisRequest(marie.getId(), prisca.getId(), lbv.getId(), oye.getId(),
                new BigDecimal("25"), "Matériel électronique", null), "agent1");
        colisService.affecterLivreur(c4.getId(), liv1.getId());
        colisService.changerStatut(c4.getId(), new StatutRequest(StatutColis.EN_TRANSIT, null, null, null), null);
        colisService.changerStatut(c4.getId(), new StatutRequest(StatutColis.ARRIVE, null, null, null), null);
        colisService.changerStatut(c4.getId(), new StatutRequest(StatutColis.LIVRE, "Remise en main propre",
                "Prisca Ondo", null), null);
        // le colis livre date de quelques jours : utile pour les statistiques de delais
        Colis livre = colisRepository.findById(c4.getId()).orElseThrow();
        livre.setDateEnregistrement(LocalDateTime.now().minusDays(2).minusHours(5));
        colisRepository.save(livre);

        Colis c5 = colisService.enregistrer(new ColisRequest(jc.getId(), marie.getId(), fcv.getId(), lbv.getId(),
                new BigDecimal("8"), "Produits agricoles", null), "agent1");
        colisService.affecterLivreur(c5.getId(), liv2.getId());
        colisService.changerStatut(c5.getId(), new StatutRequest(StatutColis.EN_TRANSIT, null, null, null), null);

        // Livraison locale (meme ville) : scooter automatique, de l'agence de Libreville a Owendo
        Colis c6 = colisService.enregistrer(new ColisRequest(pierre.getId(), marie.getId(), lbv.getId(), lbv.getId(),
                new BigDecimal("2"), "Colis livraison locale", null), "agent1");
        colisService.affecterLivreur(c6.getId(), liv1.getId());
        colisService.changerStatut(c6.getId(), new StatutRequest(StatutColis.EN_TRANSIT, null, null, null), null);

        reclamationService.deposer(new ReclamationPubliqueRequest(c2.getNumeroSuivi(), "Marie Obiang", "066222222",
                "Retard de livraison", "Mon colis devait arriver hier à Port-Gentil, pouvez-vous vérifier ?"));

        // Une demande d'envoi en attente (deposee par client1), a valider par l'agent
        demandeService.creer(pierre, new DemandeRequest(lbv.getId(), oye.getId(), "Essono", "Carine", "077999999",
                "Centre-ville, Oyem", 1.5990, 11.5800, new BigDecimal("4"), "Cadeaux d'anniversaire", null));

        LOG.info("Donnees de demonstration chargees.");
        LOG.info("Colis de demo pour la carte (a livrer a Akanda, scooter) : {}", c3.getNumeroSuivi());
        LOG.info("Colis Libreville -> Port-Gentil (bateau) : {}  | livraison locale Libreville -> Owendo (scooter) : {}",
                c2.getNumeroSuivi(), c6.getNumeroSuivi());
    }

    private Agence agence(String code, String nom, String ville, double latitude, double longitude,
                          boolean routier, boolean portuaire, boolean aeroport) {
        Agence a = new Agence();
        a.setRoutier(routier);
        a.setPortuaire(portuaire);
        a.setAeroport(aeroport);
        a.setCode(code);
        a.setNom(nom);
        a.setVille(ville);
        a.setLatitude(latitude);
        a.setLongitude(longitude);
        return agenceRepository.save(a);
    }

    private void tarifs(Agence destination, double[][] tranches, int[] montants) {
        List<Tarif> liste = new ArrayList<>();
        for (int i = 0; i < tranches.length; i++) {
            Tarif t = new Tarif();
            t.setDestination(destination);
            t.setPoidsMin(BigDecimal.valueOf(tranches[i][0]));
            t.setPoidsMax(BigDecimal.valueOf(tranches[i][1]));
            t.setMontant(BigDecimal.valueOf(montants[i]));
            liste.add(t);
        }
        tarifRepository.saveAll(liste);
    }

    private Utilisateur utilisateur(String username, String motDePasse, String nomComplet, Role role) {
        Utilisateur u = new Utilisateur();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(motDePasse));
        u.setNomComplet(nomComplet);
        u.setRole(role);
        u.setActif(true);
        return utilisateurRepository.save(u);
    }

    private Livreur livreur(String matricule, String nom, String prenom, String telephone, Agence agence, Utilisateur u) {
        Livreur l = new Livreur();
        l.setMatricule(matricule);
        l.setNom(nom);
        l.setPrenom(prenom);
        l.setTelephone(telephone);
        l.setDisponible(true);
        l.setAgence(agence);
        l.setUtilisateur(u);
        return livreurRepository.save(l);
    }

    private Client client(String nom, String prenom, String telephone, String email, String adresse,
                          String quartier, double latitude, double longitude) {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setTelephone(telephone);
        c.setEmail(email);
        c.setAdresse(adresse);
        c.setQuartier(quartier);
        c.setLatitude(latitude);
        c.setLongitude(longitude);
        return clientRepository.save(c);
    }
}
