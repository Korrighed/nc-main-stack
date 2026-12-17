package nc.annuaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Classe parente de toutes les entités : porte les quatre champs d'audit exigés par la consigne.
 * N'a pas de table propre ; ses colonnes sont présentes dans la table de chaque entité fille.
 * Les valeurs sont remplies par Spring Data JPA, jamais à la main (pas de setter).
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    /** Instant de création de la ligne. Rempli à l'insertion, jamais modifié ensuite. */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Instant de la dernière modification. Rempli à l'insertion puis à chaque mise à jour. */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Auteur de la création ("system" tant que l'authentification n'existe pas). Jamais modifié ensuite. */
    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    /** Auteur de la dernière modification. */
    @LastModifiedBy
    @Column(name = "updated_by", nullable = false, length = 100)
    private String updatedBy;

    /**
     * Force la prise en compte d'une modification que Hibernate ne voit pas sur la ligne elle-même
     * (ex. seules les communes d'une fiche ont changé : seule la table de liaison est écrite).
     * Modifier updatedAt rend l'entité « sale » : Hibernate envoie un UPDATE, et l'audit remplace
     * alors updatedAt et updatedBy par leurs vraies valeurs (@LastModifiedDate, @LastModifiedBy).
     */
    public void markAsModified() {
        this.updatedAt = Instant.now();
    }
}
