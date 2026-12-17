package nc.annuaire.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.ProfessionalDetailDto;
import nc.annuaire.dto.ProfessionalRequest;
import nc.annuaire.dto.ProfessionalSummaryDto;
import nc.annuaire.enums.Province;
import nc.annuaire.service.ProfessionalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Endpoints des fiches d'annuaire.
 */
@RestController
@RequestMapping("/api/professionals")
@RequiredArgsConstructor
public class ProfessionalController {

    private final ProfessionalService professionalService;

    /**
     * GET /api/professionals?professionId=&cityId=&province= : recherche des fiches actives.
     * Paramètres facultatifs, combinés en ET. province : SUD, NORD ou ILES_LOYAUTE.
     */
    @GetMapping
    public List<ProfessionalSummaryDto> search(
            @RequestParam(required = false) Long professionId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Province province) {
        return professionalService.search(professionId, cityId, province);
    }

    /** GET /api/professionals/{id} : fiche détaillée. 404 si inconnue. */
    @GetMapping("/{id}")
    public ProfessionalDetailDto findById(@PathVariable Long id) {
        return professionalService.findById(id);
    }

    /**
     * POST /api/professionals : crée une fiche.
     * {@code @Valid} déclenche les règles du DTO ; en cas d'échec, réponse 400 avant d'entrer dans la méthode.
     * Réponse 201 Created, avec l'en-tête Location pointant vers la nouvelle fiche.
     */
    @PostMapping
    public ResponseEntity<ProfessionalDetailDto> create(@Valid @RequestBody ProfessionalRequest request) {
        ProfessionalDetailDto created = professionalService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** PUT /api/professionals/{id} : modifie une fiche. Réponse 200 avec la fiche à jour. */
    @PutMapping("/{id}")
    public ProfessionalDetailDto update(@PathVariable Long id, @Valid @RequestBody ProfessionalRequest request) {
        return professionalService.update(id, request);
    }
}
