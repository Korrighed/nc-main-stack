package nc.annuaire.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.CityDto;
import nc.annuaire.dto.ProfessionDto;
import nc.annuaire.mapper.ReferenceMapper;
import nc.annuaire.repository.CityRepository;
import nc.annuaire.repository.ProfessionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lecture des référentiels pour les listes déroulantes du front.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceService {

    private final ProfessionRepository professionRepository;
    private final CityRepository cityRepository;
    private final ReferenceMapper referenceMapper;

    /** Tous les métiers, triés par libellé. */
    public List<ProfessionDto> findAllProfessions() {
        return professionRepository.findAll(Sort.by("label")).stream()
                .map(referenceMapper::toDto)
                .toList();
    }

    /** Toutes les communes, triées par nom. */
    public List<CityDto> findAllCities() {
        return cityRepository.findAll(Sort.by("name")).stream()
                .map(referenceMapper::toDto)
                .toList();
    }
}
