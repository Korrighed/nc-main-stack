package nc.annuaire.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.CityDto;
import nc.annuaire.dto.ProfessionDto;
import nc.annuaire.service.ReferenceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints des référentiels, en lecture seule.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferenceController {

    private final ReferenceService referenceService;

    /** GET /api/professions : liste des métiers, triée par libellé. */
    @GetMapping("/professions")
    public List<ProfessionDto> listProfessions() {
        return referenceService.findAllProfessions();
    }

    /** GET /api/cities : liste des communes, triée par nom. */
    @GetMapping("/cities")
    public List<CityDto> listCities() {
        return referenceService.findAllCities();
    }
}
