package ga.inptic.suivicolis.controller;

import ga.inptic.suivicolis.dto.SupervisionReponse;
import ga.inptic.suivicolis.service.SupervisionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Supervision reservee a l'administrateur. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class SupervisionController {

    private final SupervisionService supervisionService;

    public SupervisionController(SupervisionService supervisionService) {
        this.supervisionService = supervisionService;
    }

    @GetMapping("/supervision")
    public SupervisionReponse supervision() {
        return supervisionService.vue();
    }
}
