package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.*;
import ga.inptic.suivicolis.service.PersonnelService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** L'administrateur enregistre les agents, livreurs et autres administrateurs. */
@RestController
@RequestMapping("/api/admin/personnel")
@PreAuthorize("hasRole('ADMIN')")
public class PersonnelController {

    private final PersonnelService personnelService;

    public PersonnelController(PersonnelService personnelService) {
        this.personnelService = personnelService;
    }

    @GetMapping
    public List<PersonnelReponse> lister() {
        return personnelService.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonnelReponse creer(@Valid @RequestBody PersonnelRequest req) {
        return personnelService.creer(req);
    }
}
