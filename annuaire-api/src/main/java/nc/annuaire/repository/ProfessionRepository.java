package nc.annuaire.repository;

import nc.annuaire.entity.Profession;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès à la table profession. Spring Data génère l'implémentation au démarrage
 * (findAll, findById, save...) : aucune requête à écrire.
 */
public interface ProfessionRepository extends JpaRepository<Profession, Long> {
}
