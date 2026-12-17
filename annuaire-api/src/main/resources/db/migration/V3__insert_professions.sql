-- V3 : métiers proposés dans la recherche et le formulaire. Liste plate (docs/DATA-MODEL.md § 5).
-- Familles en commentaire pour la lecture uniquement : elles ne sont pas stockées.
-- Champs d'audit remplis par les valeurs par défaut de V1 (now(), 'system').

INSERT INTO profession (label) VALUES
    -- Santé
    ('Médecin généraliste'),
    ('Pédiatre'),
    ('Gynécologue'),
    ('Dermatologue'),
    ('Ophtalmologue'),
    ('Chirurgien-dentiste'),
    ('Kinésithérapeute'),
    ('Infirmier'),
    ('Sage-femme'),
    ('Ostéopathe'),
    ('Orthophoniste'),
    ('Psychologue'),
    ('Podologue'),
    ('Diététicien'),
    ('Pharmacien'),
    ('Vétérinaire'),
    -- Beauté
    ('Coiffeur'),
    ('Barbier'),
    ('Esthéticien'),
    -- Bâtiment et dépannage
    ('Plombier'),
    ('Électricien'),
    ('Climaticien'),
    ('Menuisier'),
    ('Maçon'),
    ('Peintre en bâtiment'),
    ('Serrurier'),
    ('Jardinier paysagiste'),
    ('Mécanicien automobile'),
    -- Conseil et services
    ('Avocat'),
    ('Notaire'),
    ('Expert-comptable'),
    ('Professeur particulier'),
    ('Photographe');
