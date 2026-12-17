-- V6 : téléphone stocké au format international E.164 (+687 suivi de 6 chiffres, sans espace).
-- Remplace le format local à 6 chiffres de V4 et convertit les fiches existantes (dont celles de V5). Décision du 2026-12-08 : docs/DATA-MODEL.md § 1.
-- Le front ajoute +687 à la saisie ; l'API refuse tout autre format.

ALTER TABLE professional DROP CONSTRAINT ck_professional_phone;

-- USING convertit chaque ligne existante : 271104 devient +687271104.
ALTER TABLE professional ALTER COLUMN phone TYPE char(10) USING '+687' || phone;

-- Numéro calédonien E.164 : +687 puis 6 chiffres (RI-08).
ALTER TABLE professional ADD CONSTRAINT ck_professional_phone CHECK (phone ~ '^\+687[0-9]{6}$');
