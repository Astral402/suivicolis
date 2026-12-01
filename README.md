# Suivicolis — Suivi de colis et de livraison

Projet Spring Boot (module Framework Java, INPTIC) — **Thème 16**.
API REST sécurisée par JWT : enregistrement des colis, tarification, numéro de suivi, statuts,
affectation des livreurs, historique public et réclamations. Elle est complétée par un **espace client**
(inscription, position sur la carte, demandes d'envoi) et un **suivi cartographique en direct** du livreur,
avec des pages web légères (Leaflet + OpenStreetMap) utilisables sur ordinateur et sur téléphone. Le **mode de transport** (scooter, route, bateau, avion) s'adapte automatiquement à la géographie et à la distance, et l'**administrateur** dispose d'une page de supervision.

- Java 17+ · Spring Boot 3.3.5 · Spring Data JPA · Spring Security (JWT + BCrypt) · MySQL 8 / MariaDB
- Architecture en couches : `controller` → `service` → `repository` → `model` (+ `dto`, `exception`, `security`, `util`)

## 1. Prérequis
| Outil | Remarque |
|---|---|
| JDK 17 ou plus | `java -version` |
| Maven 3.9+ | `mvn -v` — ou utiliser l'IDE (IntelliJ embarque Maven) |
| MySQL / MariaDB | WAMP, XAMPP ou MySQL Server, démarré sur le port 3306 |
| Postman | pour tester l'API |

## 2. Lancer le projet

### Option A — VS Code
1. Installer l'extension **Extension Pack for Java** (et *Spring Boot Extension Pack*).
2. `Fichier > Ouvrir le dossier…` → choisir le dossier `suivicolis` (celui qui contient `pom.xml`).
3. Attendre l'import Maven, puis ouvrir `SuivicolisApplication.java` et cliquer sur **Run**.

### Option B — IntelliJ IDEA
`File > Open` → sélectionner `pom.xml` → *Open as Project* → lancer `SuivicolisApplication`.

### Option C — Terminal
```bash
mvn spring-boot:run
```
> Android Studio n'est pas nécessaire : VS Code ou IntelliJ suffisent.

### Base de données
Par défaut l'application se connecte à `localhost:3306` avec **root** et un **mot de passe vide**
(configuration WAMP/XAMPP). La base `suivicolis` est **créée automatiquement**, ainsi que les tables.
Au premier démarrage (base vide), des **données de démonstration** sont chargées.

Si votre MySQL a un mot de passe, définissez avant de lancer :
```bash
# Windows (PowerShell)
$env:DB_USER="root"; $env:DB_PASSWORD="votre_mot_de_passe"
# Linux / macOS
export DB_USER=root DB_PASSWORD=votre_mot_de_passe
```
(Dans VS Code / IntelliJ : ajouter ces variables dans la configuration d'exécution.)

Le script `database/suivicolis.sql` est **facultatif** : il crée la base, les tables et les mêmes données de démo
(à exécuter avec phpMyAdmin ou `mysql -u root < database/suivicolis.sql`).

Au démarrage, la console affiche un numéro de suivi d'exemple pour tester le suivi public.

## 3. Comptes de démonstration
| Rôle | Identifiant | Mot de passe | Droits principaux |
|---|---|---|---|
| ADMIN | `admin` | `Admin@2026` | Tout : supervision (qui envoie quoi, quel livreur livre quoi), agences, tarifs, livreurs, utilisateurs, journal, suppression de colis |
| AGENT | `agent1` | `Agent@2026` | Clients, colis, affectation, statuts, réclamations, tableau de bord |
| LIVREUR | `livreur1`, `livreur2` | `Livreur@2026` | Ses propres colis uniquement, changement de statut |
| CLIENT | `client1` (ou inscription libre) | `Client@2026` | Son profil et sa position, ses demandes d'envoi, ses colis |
| Visiteur | *(sans compte)* | — | Suivi par numéro sur la carte, dépôt de réclamation (`/api/public/**`) |

## 4. Pages web (espace client, agent, livreur, carte)
Une fois l'application lancée, ouvrir **http://localhost:8080** (internet requis pour charger la carte OpenStreetMap).

| Page | Rôle | Contenu |
|---|---|---|
| `/` | tous | Suivi par numéro, connexion, comptes de démo |
| `/inscription.html` | visiteur | Création d'un compte client : coordonnées + clic sur la carte pour sa position |
| `/client.html` | CLIENT | Mes colis (envoyés et reçus), nouvelle demande d'envoi (lieu de livraison sur la carte, estimation du prix), mes demandes, mon profil |
| `/admin.html` | ADMIN | **Supervision** : tous les colis (expéditeur, destinataire, trajet, mode, livreur, statut), activité de chaque livreur, carte globale des livreurs, journal des actions. **Personnel** : enregistrement des livreurs, agents et administrateurs (compte + fiche), désactivation, nouveau mot de passe. **Agences** : ajout et modification, position sur la carte, accès route / port / aéroport |
| `/agent.html` | AGENT, ADMIN | Demandes à accepter ou refuser, colis (affectation du livreur, changement de statut), tableau de bord |
| `/livreur.html` | LIVREUR | Mes colis, carte avec **itinéraire OSRM**, **suivi GPS en direct** ou **simulation** le long de la route, signalement d'un imprévu, changement de statut |
| `/suivi.html?numero=…` | public | **Carte en direct** : agences, lieu de livraison, véhicule (bateau, avion, camion ou scooter selon l'étape), distance restante, heure d'arrivée estimée, imprévus, historique |

### Modes de transport et tarifs
Le mode dépend de la géographie : chaque agence indique si elle est accessible par la **route**, si elle a un **port** et un **aéroport**.

| Situation | Modes proposés | Choix du client |
|---|---|---|
| Même ville (même agence) | Scooter | Automatique, sans choix |
| Ville non reliée par la route (ex. Libreville → Port-Gentil) | Bateau, Avion | Oui |
| Villes reliées par la route (ex. Libreville → Franceville) | Route, Avion | Oui |
| Ports aux deux extrémités et route (ex. Libreville → Lambaréné) | Route, Bateau, Avion | Oui |

- L'avion n'est proposé qu'à partir de **100 km** entre les deux agences. Sans choix du client, le mode **le moins cher** est retenu.
- **Prix = tarif de base (poids × destination) × coefficient du mode** : scooter 0,5 · route 1,0 · bateau 0,9 · avion 2,0.
  L'avion est plus rapide mais plus cher ; le bateau, plus lent (embarquement de 90 min), est moins cher.
- Le trajet entre agences se fait par le mode choisi ; **le dernier kilomètre (agence → client) se fait toujours en scooter**. La carte affiche donc ⛴️ ou ✈️ ou 🚚 entre les villes, puis 🛵 en ville.
- Le client voit les offres (prix et durée estimée) avec « Voir les modes de transport et les prix » (`GET /api/tarifs/modes`).
- Les caractéristiques d'une agence (`routier`, `portuaire`, `aeroport`) se modifient avec `PUT /api/agences/{id}`.

### Parcours de démonstration (5 minutes)
1. **Client** : se connecter (`client1`) → *Envoyer un colis* → choisir les agences, le poids, le destinataire et son lieu sur la carte → *Voir les modes de transport et les prix* (comparer bateau et avion pour Port-Gentil) → *Envoyer ma demande*.
2. **Agent** (`agent1`) : onglet *Demandes d'envoi* → *Accepter* → un numéro de suivi est créé. Onglet *Colis* : affecter `LIV-001` puis passer le colis à *EN TRANSIT* puis *ARRIVE*.
3. **Carte** : ouvrir `suivi.html?numero=…` sur l'ordinateur (vidéoprojecteur).
4. **Livreur** (`livreur1`, sur le téléphone) : ouvrir le colis → *Simuler le trajet* : le scooter 🛵 avance sur la carte du client, la distance et l'heure d'arrivée se mettent à jour.
5. **Imprévu** : « Embouteillage, 20 minutes » → le client voit l'alerte et le nouveau délai. Puis *Passer à : LIVRE* (nom du réceptionnaire).
6. **Administrateur** (`admin`) : ouvrir la page de supervision pour voir tous les colis, qui les envoie et les reçoit, quel livreur livre quoi, et la position des livreurs sur la carte.

Colis de démonstration disponibles dès le premier démarrage (numéros affichés dans la console) :
un colis **Libreville → Port-Gentil en bateau** (`EN_TRANSIT`), un colis **Port-Gentil → Libreville arrivé à l'agence** à livrer à Akanda en scooter, et une **livraison locale** Libreville → Owendo en scooter.

Pour la simulation d'un colis `EN_TRANSIT` entre deux agences, le point part de l'agence d'origine et rejoint l'agence de destination ;
dès que le colis est `ARRIVE`, la simulation relie l'agence au client (scooter).

### Tester avec son téléphone
- Le PC et le téléphone doivent être sur le **même réseau** (Wi-Fi ou partage de connexion du téléphone).
- Trouver l'adresse IP du PC (`ipconfig` sous Windows, ligne *IPv4*), puis ouvrir `http://ADRESSE_IP:8080` sur le téléphone.
- Autoriser le port **8080** dans le pare-feu Windows si la page ne s'ouvre pas.
- **GPS réel** : les navigateurs n'autorisent le GPS que sur HTTPS ou `localhost`. Sur `http://ADRESSE_IP:8080` le bouton *GPS réel* sera donc refusé :
  utilisez la **simulation** (qui appelle exactement la même API que le GPS), ou un tunnel HTTPS (par exemple ngrok ou Cloudflare Tunnel) pour tester le vrai GPS.
- Pour que la carte soit juste : les coordonnées des agences sont **approximatives** (Libreville = centre-ville). Corrigez-les avec `PUT /api/agences/1` (voir Postman, dossier 11) ou directement dans la base.

### GPS en direct et itinéraire (même démarche que l'application mobile)
La page livreur reprend la logique de l'application Flutter (Geolocator + OSRM), adaptée au navigateur :
1. **GPS activé ?** Le bouton *Vérifier le GPS* contrôle que la géolocalisation est possible (connexion sécurisée, navigateur compatible).
2. **Autorisation** : le navigateur demande la permission de localisation ; un refus affiche un message clair.
3. **Position haute précision** : `enableHighAccuracy`, avec la précision (± mètres) affichée et un cercle sur la carte.
4. **Itinéraire** : *Itinéraire depuis ma position GPS* envoie départ et arrivée au service public **OSRM** (route, distance, durée), trace la ligne bleue (polyline) et ajuste le zoom sur tout le trajet.
5. **Suivi en continu** (en plus de l'application mobile, qui ne prend qu'un point) : *Suivi en direct (GPS réel)* envoie la position toutes les 3 secondes ; le client la voit bouger sur `suivi.html`, avec l'itinéraire routier recalculé.
6. **Simulation** : un point se déplace le long de la **vraie route OSRM** (ou en ligne droite sur l'eau et dans les airs), sans avoir besoin de bouger.

Entre deux villes par bateau ou par avion, il n'y a pas d'itinéraire routier : le trajet est une ligne directe. OSRM n'est utilisé que pour la route et le scooter. Le service OSRM public est une démonstration gratuite : internet est nécessaire, et en cas d'indisponibilité l'application trace une ligne directe.

#### Pour que le GPS réel fonctionne : HTTPS
Les navigateurs refusent le GPS sur une adresse `http://` autre que `localhost`. Pour la démonstration en direct avec un téléphone, ouvrez un tunnel HTTPS (gratuit, sans compte) :
```powershell
winget install Cloudflare.cloudflared      # une seule fois (sinon : winget search cloudflared)
cloudflared tunnel --url http://localhost:8080
```
La commande affiche une adresse du type `https://xxxx.trycloudflare.com`. Ouvrez **cette adresse** sur le téléphone (compte `livreur1`) et sur l'ordinateur (page de suivi, vidéoprojecteur). Laissez la fenêtre du tunnel ouverte pendant la démonstration, puis fermez-la : le site est accessible publiquement tant qu'elle tourne, donc changez les mots de passe de démonstration si vous le laissez ouvert longtemps.
Sans tunnel, la **simulation** fonctionne partout.

## 5. Tester avec Postman
1. Importer `postman/Suivicolis.postman_collection.json`.
2. Dossier **1 – Authentification** : exécuter un *Login* → le jeton est enregistré automatiquement.
3. Exécuter les autres dossiers dans l'ordre. Se reconnecter en `livreur1` pour le dossier 6, puis en `admin` ou `agent1`.
4. Pour le suivi public, copier un vrai numéro de suivi dans la variable `numeroSuivi` de la collection.

Les jetons durent 120 minutes (`app.jwt.duree-minutes`).

## 6. Fonctionnalités et règles du thème 16
| Réf. | Contenu | Où |
|---|---|---|
| F1 | Enregistrement d'un colis | `POST /api/colis` |
| F2 | Tarification poids × destination | `TarifService.calculerMontant`, `GET /api/tarifs/calcul` |
| F3 | Numéro de suivi unique (`GAB20261124-7K2P9Q`) | `ColisService.genererNumeroSuivi` |
| F4 | Statuts ENREGISTRE → EN_TRANSIT → ARRIVE → LIVRE | `PATCH /api/colis/{id}/statut` |
| F5 | Affectation d'un livreur | `PATCH /api/colis/{id}/livreur` |
| F6 | Historique public par numéro | `GET /api/public/suivi/{numero}` |
| F7 | Réclamations | `POST /api/public/reclamations`, `/api/reclamations` |
| R1 | Ordre strict des statuts, aucun retour en arrière | `ColisService.changerStatut` |
| R2 | Colis livré verrouillé (modification, suppression, affectation refusées → 409) | `verifierNonLivre` |
| R3 | Tarif = grille poids × destination (tranches sans chevauchement) | `TarifService` |
| E1 | Preuve de livraison : nom + heure de réception | `StatutRequest`, champs `nomReceptionnaire` / `dateReception` |
| E2 | Statistiques de délais (moyenne globale et par destination) | `GET /api/dashboard` |
| E3 | Espace client : inscription, position sur la carte, demandes d'envoi validées par l'agent | `/api/auth/inscription`, `/api/client/**`, `/api/demandes/**` |
| E5 | Modes de transport automatiques (scooter, route, bateau, avion) : disponibilité selon la géographie et la distance, prix et durée adaptés | `Transport`, `GET /api/tarifs/modes` |
| E7 | Itinéraire routier OSRM, GPS réel en continu et simulation le long de la route | `assets/app.js`, `/livreur.html`, `/suivi.html` |
| E8 | Enregistrement du personnel par l'administrateur (livreurs, agents) et gestion des agences | `POST /api/admin/personnel`, `/admin.html` |
| E6 | Supervision administrateur : qui envoie et reçoit quoi, charge des livreurs, carte globale | `GET /api/admin/supervision`, `/admin.html` |
| E4 | Suivi cartographique : position du livreur, distance (Haversine), heure d'arrivée estimée, imprévus | `GET /api/public/suivi/{numero}/position`, `POST /api/livreurs/ma-position`, `PATCH /api/colis/{id}/incident` |

Règle complémentaire (R4) : pour passer à LIVRE, un livreur doit être affecté et le nom du réceptionnaire est obligatoire.

### Socle commun
- **S1 Authentification / rôles** : JWT, 3 rôles + accès public, mots de passe BCrypt, `@PreAuthorize`.
- **S2 CRUD** : agences, tarifs, clients, livreurs, colis, utilisateurs ; suppression avec confirmation (`?confirmer=true`).
- **S3 Recherche, tri, pagination** : `GET /api/clients`, `/api/colis`, `/api/reclamations`, `/api/journal`.
- **S4 Validation** : Bean Validation avec messages en français.
- **S5 Gestion des erreurs** : `GestionExceptions` (`@RestControllerAdvice`), format JSON unique.
- **S6 Transactions** : `@Transactional` sur les services.
- **S7 Tableau de bord** : `GET /api/dashboard` (total, répartition par statut, taux de livraison, chiffre d'affaires, réclamations en cours, délais).
- **S8 Journalisation** : table `journal_action` (qui, quoi, quand) + `GET /api/journal` (ADMIN).
- **Tests** : `mvn test` (JUnit 5 + Mockito : règles R1 à R4, demandes d'envoi, imprévus, modes de transport, calculs de position et de distance).

## 7. Modèle de données
`Agence`, `Client`, `Utilisateur`, `Livreur` (lié à un `Utilisateur`), `Tarif` (agence de destination + tranche de poids + montant),
`Colis` (expéditeur, destinataire, agences d'origine/destination, mode de transport, livreur, statut, montant, preuve de réception, imprévu),
`SuiviColis` (historique des statuts), `Reclamation`, `JournalAction`.

## 8. Sécurité et dépôt Git
- Aucun mot de passe de base réel dans le code : `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` sont lus dans l'environnement.
  La clé JWT par défaut est une clé de **développement** : à remplacer (32 caractères minimum) en production.
- Les comptes de démo sont uniquement destinés aux tests.
- Limite connue : l'inscription d'un client ne vérifie pas le numéro de téléphone (pas de SMS). Si un agent avait déjà enregistré une fiche avec ce numéro,
  elle est rattachée au nouveau compte pour que le client retrouve ses colis. En production il faudrait confirmer le numéro.
- Un client ne voit que ses propres colis, sans les coordonnées de l'autre partie ; un livreur n'accède qu'aux colis qui lui sont affectés.
- Le suivi public n'affiche aucune donnée personnelle : seulement le numéro, les villes, les statuts et le point du livreur.
- Conventions de commit conseillées : `feat:`, `fix:`, `docs:`, `test:`, `refactor:`.

## 9. Dépannage
| Symptôme | Cause probable |
|---|---|
| `Access denied for user 'root'` | Mot de passe MySQL incorrect → définir `DB_PASSWORD` |
| `Communications link failure` | MySQL n'est pas démarré (WAMP/XAMPP) |
| `Port 8080 was already in use` | Changer `server.port` dans `application.properties` |
| `401` sur toutes les requêtes | Jeton absent ou expiré → refaire le *Login* |
| `403` | Le rôle connecté n'a pas le droit (ex. livreur sur un colis qui n'est pas le sien) |
| La carte reste grise | Pas d'accès internet (tuiles OpenStreetMap) |
| Erreur de colonne, ou modes de transport absents après une mise à jour | La base a été créée avec une ancienne version : la supprimer (phpMyAdmin > base `suivicolis` > Supprimer) puis relancer, les tables et les données de démo sont recréées |
| *GPS réel* refusé sur le téléphone | Le GPS exige HTTPS ou localhost : utiliser la simulation |
| Le bouton « GPS réel » refuse de démarrer | Ouvrez le site en HTTPS (tunnel) ou utilisez la simulation ; autorisez la localisation dans le navigateur |
| Colonne ou table introuvable après mise à jour du projet | Supprimer la base `suivicolis` pour la recréer avec les nouvelles colonnes, ou laisser `ddl-auto=update` les ajouter |
