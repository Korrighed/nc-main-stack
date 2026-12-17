-- V7 : téléphone international accepté (E.164 général), au lieu du seul format calédonien de V6.
-- Décision du 2026-12-10 : docs/DATA-MODEL.md § 1.
-- Les fiches existantes (+687 puis 6 chiffres) respectent déjà la nouvelle règle : aucune conversion.

ALTER TABLE professional DROP CONSTRAINT ck_professional_phone;

-- 16 = '+' et 15 chiffres au plus (maximum de la norme E.164).
ALTER TABLE professional ALTER COLUMN phone TYPE varchar(16);

-- '+', puis un indicatif pays qui ne commence pas par 0, puis le numéro : 7 à 15 chiffres au total (RI-08).
ALTER TABLE professional ADD CONSTRAINT ck_professional_phone CHECK (phone ~ '^\+[1-9][0-9]{6,14}$');
