-- V5 : fiches de démonstration. Personnes et coordonnées fictives.
-- Emails en example.com : domaine réservé à la documentation (RFC 2606), n'appartient à personne.
-- Téléphones stockés sur 6 chiffres ; le front affiche +687 xx xx xx.
-- Couvre : 3 provinces, professionnels nomades (plusieurs communes), une fiche INACTIVE, noms accentués ou composés.
-- Fiches. Le métier est retrouvé par son libellé : un libellé mal écrit ferait disparaître la ligne (voir contrôle en fin de fichier).
INSERT INTO professional (last_name, first_name, phone, email, address, status, profession_id)
SELECT v.last_name, v.first_name, v.phone, v.email, v.address, v.status, p.id
FROM (VALUES
    ('Martin',    'Sophie',      '271104', 'sophie.martin@example.com',     '12 rue de Sébastopol',       'ACTIVE',   'Médecin généraliste'),
    ('Nguyen',    'Thanh',       '413587', 'thanh.nguyen@example.com',      '5 avenue de la Vallée',      'ACTIVE',   'Médecin généraliste'),
    ('Lefèvre',   'Claire',      '253318', 'claire.lefevre@example.com',    '8 rue Jules Ferry',          'ACTIVE',   'Kinésithérapeute'),
    ('Tuifua',    'Malia',       '782045', 'malia.tuifua@example.com',      NULL,                         'ACTIVE',   'Infirmier'),
    ('Bernard',   'Luc',         '796312', 'luc.bernard@example.com',       NULL,                         'ACTIVE',   'Plombier'),
    ('Hnawia',    'Paul',        '455120', 'paul.hnawia@example.com',       'Tribu de Hnathalo',          'ACTIVE',   'Coiffeur'),
    ('Dubois',    'Émilie',      '473906', 'emilie.dubois@example.com',     '3 rue de la Plaine',         'ACTIVE',   'Coiffeur'),
    ('Poedi',     'Marc',        '768834', 'marc.poedi@example.com',        NULL,                         'ACTIVE',   'Électricien'),
    ('Richard',   'Anne-Laure',  '475261', 'anne-laure.richard@example.com','14 rue du Commerce',         'ACTIVE',   'Chirurgien-dentiste'),
    ('Faivre',    'Thomas',      '441789', 'thomas.faivre@example.com',     'Route territoriale 1',       'ACTIVE',   'Vétérinaire'),
    ('Ihage',     'Lucie',       '454473', 'lucie.ihage@example.com',       NULL,                         'ACTIVE',   'Sage-femme'),
    ('Moreau',    'Julien',      '286650', 'julien.moreau@example.com',     '27 avenue du Maréchal Foch', 'INACTIVE', 'Avocat'),
    ('Wakié',     'Georges',     '758219', 'georges.wakie@example.com',     NULL,                         'ACTIVE',   'Mécanicien automobile'),
    ('Lopez',     'Isabelle',    '441932', 'isabelle.lopez@example.com',    '2 rue Simone Dremon',        'ACTIVE',   'Pharmacien'),
    ('Fournier',  'Kevin',       '799404', 'kevin.fournier@example.com',    NULL,                         'ACTIVE',   'Climaticien'),
    ('Haocas',    'Jeanne',      '456681', 'jeanne.haocas@example.com',     NULL,                         'ACTIVE',   'Esthéticien'),
    ('Garnier',   'Pierre',      '473577', 'pierre.garnier@example.com',    '1 place de la Mairie',       'ACTIVE',   'Notaire'),
    ('Naouna',    'Céline',      '777160', 'celine.naouna@example.com',     NULL,                         'ACTIVE',   'Orthophoniste'),
    ('D''Almeida','Rose-Marie',  '262918', 'rose-marie.dalmeida@example.com','40 rue Austerlitz',         'ACTIVE',   'Professeur particulier'),
    ('Roux',      'Mathieu',     '243375', 'mathieu.roux@example.com',      '9 rue Georges Clemenceau',   'ACTIVE',   'Expert-comptable')
) AS v(last_name, first_name, phone, email, address, status, profession)
JOIN profession p ON p.label = v.profession;

-- Communes d'exercice. Fiche retrouvée par son email, commune par son nom.
INSERT INTO professional_city (professional_id, city_id)
SELECT pr.id, c.id
FROM (VALUES
    ('sophie.martin@example.com',       'Nouméa'),
    ('thanh.nguyen@example.com',        'Dumbéa'),
    ('claire.lefevre@example.com',      'Nouméa'),
    ('claire.lefevre@example.com',      'Le Mont-Dore'),
    ('malia.tuifua@example.com',        'Païta'),
    ('malia.tuifua@example.com',        'Dumbéa'),
    ('malia.tuifua@example.com',        'Nouméa'),
    ('luc.bernard@example.com',         'Nouméa'),
    ('luc.bernard@example.com',         'Dumbéa'),
    ('luc.bernard@example.com',         'Païta'),
    ('luc.bernard@example.com',         'Le Mont-Dore'),
    ('paul.hnawia@example.com',         'Lifou'),
    ('emilie.dubois@example.com',       'Koné'),
    ('marc.poedi@example.com',          'Koné'),
    ('marc.poedi@example.com',          'Pouembout'),
    ('marc.poedi@example.com',          'Voh'),
    ('anne-laure.richard@example.com',  'Koumac'),
    ('thomas.faivre@example.com',       'Bourail'),
    ('thomas.faivre@example.com',       'La Foa'),
    ('thomas.faivre@example.com',       'Poya Sud'),
    ('lucie.ihage@example.com',         'Maré'),
    ('julien.moreau@example.com',       'Nouméa'),
    ('georges.wakie@example.com',       'Poindimié'),
    ('georges.wakie@example.com',       'Touho'),
    ('isabelle.lopez@example.com',      'Bourail'),
    ('kevin.fournier@example.com',      'Nouméa'),
    ('kevin.fournier@example.com',      'Le Mont-Dore'),
    ('kevin.fournier@example.com',      'Dumbéa'),
    ('jeanne.haocas@example.com',       'Ouvéa'),
    ('pierre.garnier@example.com',      'Koné'),
    ('celine.naouna@example.com',       'Poya Nord'),
    ('celine.naouna@example.com',       'Koné'),
    ('rose-marie.dalmeida@example.com', 'Nouméa'),
    ('mathieu.roux@example.com',        'Nouméa')
) AS v(email, city)
JOIN professional pr ON pr.email = v.email
JOIN city c ON c.name = v.city;

-- Contrôle : un libellé, un email ou un nom de commune mal écrit ne provoque aucune erreur avec JOIN,
-- la ligne disparaît simplement. On fait donc échouer la migration si les totaux ne sont pas exacts.
DO $$
BEGIN
    IF (SELECT count(*) FROM professional) <> 20 OR (SELECT count(*) FROM professional_city) <> 34 THEN
        RAISE EXCEPTION 'V5 : fiches ou liaisons manquantes, vérifier libellés, emails et noms de communes';
    END IF;
END $$;
