package nc.annuaire.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.ProfessionalDetailDto;
import nc.annuaire.dto.ProfessionalRequest;
import nc.annuaire.dto.ProfessionalSummaryDto;
import nc.annuaire.entity.City;
import nc.annuaire.entity.Profession;
import nc.annuaire.entity.Professional;
import nc.annuaire.enums.Province;
import nc.annuaire.exception.DuplicateEmailException;
import nc.annuaire.exception.InvalidReferenceException;
import nc.annuaire.exception.ResourceNotFoundException;
import nc.annuaire.mapper.ProfessionalMapper;
import nc.annuaire.repository.CityRepository;
import nc.annuaire.repository.ProfessionRepository;
import nc.annuaire.repository.ProfessionalRepository;
import nc.annuaire.repository.ProfessionalSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique métier des fiches d'annuaire.
 * Par défaut, chaque méthode s'exécute dans une transaction en lecture seule ;
 * les méthodes d'écriture le redéclarent sans readOnly.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfessionalService {

    /** Ordre des résultats : nom puis prénom. */
    private static final Sort BY_NAME = Sort.by("lastName", "firstName");

    private final ProfessionalRepository professionalRepository;
    private final ProfessionRepository professionRepository;
    private final CityRepository cityRepository;
    private final ProfessionalMapper professionalMapper;

    /**
     * Recherche des fiches actives. Chaque filtre est facultatif (null = ignoré).
     * La conversion en DTO se fait ici, dans la transaction : les relations sont encore accessibles.
     */
    public List<ProfessionalSummaryDto> search(Long professionId, Long cityId, Province province) {
        return professionalRepository
                .findAll(ProfessionalSpecifications.search(professionId, cityId, province), BY_NAME)
                .stream()
                .map(professionalMapper::toSummaryDto)
                .toList();
    }

    /** Fiche détaillée, quel que soit son statut. 404 si l'identifiant est inconnu. */
    public ProfessionalDetailDto findById(Long id) {
        return professionalMapper.toDetailDto(getWithRelations(id));
    }

    /** Crée une fiche (statut ACTIVE). 409 si l'email est déjà pris, 400 si métier ou commune inconnus. */
    @Transactional
    public ProfessionalDetailDto create(ProfessionalRequest request) {
        ProfessionalRequest input = normalize(request);
        if (professionalRepository.existsByEmail(input.email())) {
            throw new DuplicateEmailException(input.email());
        }
        Professional professional = new Professional();
        professionalMapper.updateEntity(professional, input,
                resolveProfession(input.professionId()), resolveCities(input.cityIds()));
        // saveAndFlush : l'INSERT part tout de suite, l'audit (dates, auteur) est rempli avant la conversion en DTO.
        return professionalMapper.toDetailDto(professionalRepository.saveAndFlush(professional));
    }

    /** Modifie une fiche. 404 si elle n'existe pas, 409 si l'email appartient à une autre fiche. */
    @Transactional
    public ProfessionalDetailDto update(Long id, ProfessionalRequest request) {
        ProfessionalRequest input = normalize(request);
        Professional professional = getWithRelations(id);
        if (professionalRepository.existsByEmailAndIdNot(input.email(), id)) {
            throw new DuplicateEmailException(input.email());
        }
        professionalMapper.updateEntity(professional, input,
                resolveProfession(input.professionId()), resolveCities(input.cityIds()));
        // saveAndFlush : l'UPDATE part tout de suite, updatedAt est à jour dans la réponse.
        return professionalMapper.toDetailDto(professionalRepository.saveAndFlush(professional));
    }

    /** Fiche avec métier et communes, ou 404. */
    private Professional getWithRelations(Long id) {
        return professionalRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune fiche avec l'identifiant " + id + "."));
    }

    /** Métier existant, ou 400 sur le champ professionId. */
    private Profession resolveProfession(Long professionId) {
        return professionRepository.findById(professionId)
                .orElseThrow(() -> new InvalidReferenceException("professionId",
                        "Aucun métier avec l'identifiant " + professionId + "."));
    }

    /** Communes existantes, ou 400 sur le champ cityIds si au moins un identifiant est inconnu. */
    private Set<City> resolveCities(Set<Long> cityIds) {
        List<City> cities = cityRepository.findAllById(cityIds);
        if (cities.size() != cityIds.size()) {
            throw new InvalidReferenceException("cityIds", "Une ou plusieurs communes sont inconnues.");
        }
        return new HashSet<>(cities);
    }

    /** Retire les espaces en début et fin de saisie ; une adresse vide devient null. */
    private ProfessionalRequest normalize(ProfessionalRequest request) {
        String address = request.address() == null || request.address().isBlank()
                ? null : request.address().strip();
        return new ProfessionalRequest(
                request.lastName().strip(),
                request.firstName().strip(),
                request.phone().strip(),
                request.email().strip(),
                address,
                request.professionId(),
                request.cityIds());
    }
}
