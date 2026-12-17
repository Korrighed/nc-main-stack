package nc.annuaire.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * Données envoyées par le front pour créer (POST) ou modifier (PUT) une fiche.
 * Chaque taille maximale est identique à celle de la colonne en base (règle RI-15).
 *
 * @param lastName     nom de famille, obligatoire
 * @param firstName    prénom(s), obligatoire
 * @param phone        téléphone au format E.164 (ex. "+687271104"), obligatoire
 * @param email        adresse email, obligatoire, unique
 * @param address      rue et numéro, facultatif
 * @param professionId identifiant du métier, obligatoire
 * @param cityIds      identifiants des communes d'exercice, au moins une
 */
public record ProfessionalRequest(

        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 255, message = "Le nom ne doit pas dépasser 255 caractères.")
        String lastName,

        @NotBlank(message = "Le prénom est obligatoire.")
        @Size(max = 255, message = "Le prénom ne doit pas dépasser 255 caractères.")
        String firstName,

        @NotBlank(message = "Le téléphone est obligatoire.")
        @Pattern(regexp = "^\\+[1-9][0-9]{6,14}$",
                message = "Le téléphone doit être au format international, sans espace (ex. +687271104).")
        String phone,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        @Size(max = 254, message = "L'email ne doit pas dépasser 254 caractères.")
        String email,

        @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères.")
        String address,

        @NotNull(message = "Le métier est obligatoire.")
        Long professionId,

        @NotEmpty(message = "Au moins une commune est obligatoire.")
        Set<Long> cityIds) {
}
