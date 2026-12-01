package ga.inptic.suivicolis.service;

import ga.inptic.suivicolis.util.Geo;
import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.exception.*;
import ga.inptic.suivicolis.model.*;
import ga.inptic.suivicolis.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ColisRepository colisRepository;
    private final JournalService journal;

    public ClientService(ClientRepository clientRepository, ColisRepository colisRepository, JournalService journal) {
        this.clientRepository = clientRepository;
        this.colisRepository = colisRepository;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public Page<Client> rechercher(String q, Pageable pageable) {
        String terme = q == null ? "" : q.trim();
        return clientRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrTelephoneContaining(
                terme, terme, terme, pageable);
    }

    @Transactional(readOnly = true)
    public Client trouver(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Client introuvable (id = " + id + ")"));
    }

    @Transactional
    public Client creer(Client client) {
        Geo.verifier(client.getLatitude(), client.getLongitude());
        client.setId(null);
        client.setUtilisateur(null);
        Client enregistre = clientRepository.save(client);
        journal.enregistrer("CREATION_CLIENT", enregistre.getNom() + " " + enregistre.getPrenom());
        return enregistre;
    }

    @Transactional
    public Client modifier(Long id, Client donnees) {
        Client client = trouver(id);
        client.setNom(donnees.getNom());
        client.setPrenom(donnees.getPrenom());
        client.setTelephone(donnees.getTelephone());
        client.setEmail(donnees.getEmail());
        client.setAdresse(donnees.getAdresse());
        Geo.verifier(donnees.getLatitude(), donnees.getLongitude());
        if (donnees.getQuartier() != null) {
            client.setQuartier(donnees.getQuartier());
        }
        if (donnees.getLatitude() != null && donnees.getLongitude() != null) {
            client.setLatitude(donnees.getLatitude());
            client.setLongitude(donnees.getLongitude());
        }
        journal.enregistrer("MODIFICATION_CLIENT", "id=" + id);
        return clientRepository.save(client);
    }

    @Transactional
    public void supprimer(Long id) {
        Client client = trouver(id);
        if (colisRepository.existsByExpediteurIdOrDestinataireId(id, id)) {
            throw new ConflitException("Suppression impossible : ce client est lié à des colis");
        }
        clientRepository.delete(client);
        journal.enregistrer("SUPPRESSION_CLIENT", client.getNom() + " " + client.getPrenom());
    }
}
