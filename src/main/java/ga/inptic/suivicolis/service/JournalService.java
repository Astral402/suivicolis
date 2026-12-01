package ga.inptic.suivicolis.service;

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

/** Journalisation des actions (S8) : qui a fait quoi, et quand. */
@Service
public class JournalService {

    private final JournalRepository journalRepository;

    public JournalService(JournalRepository journalRepository) {
        this.journalRepository = journalRepository;
    }

    /** Enregistre une action en deduisant l'auteur du contexte de securite. */
    @Transactional
    public void enregistrer(String action, String details) {
        org.springframework.security.core.Authentication a =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String auteur;
        if (a == null) {
            auteur = "systeme";
        } else if (a instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            auteur = "public";
        } else {
            auteur = a.getName();
        }
        enregistrerPar(auteur, action, details);
    }

    @Transactional
    public void enregistrerPar(String auteur, String action, String details) {
        JournalAction j = new JournalAction();
        j.setUtilisateur(auteur);
        j.setAction(action);
        j.setDetails(details != null && details.length() > 500 ? details.substring(0, 500) : details);
        j.setDateHeure(LocalDateTime.now());
        journalRepository.save(j);
    }

    @Transactional(readOnly = true)
    public Page<JournalAction> lister(Pageable pageable) {
        return journalRepository.findAll(pageable);
    }
}
