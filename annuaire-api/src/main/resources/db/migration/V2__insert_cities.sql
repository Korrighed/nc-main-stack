-- V2 : communes de Nouvelle-Calédonie. 34 lignes pour 33 communes : Poya, à cheval sur deux provinces, en a deux.
-- Source : « Communes de la Nouvelle-Calédonie », Gouvernement de la Nouvelle-Calédonie, data.gouv.nc.
--          Dernière mise à jour des données : 2020-07-29.
--          https://data.gouv.nc/explore/dataset/communes-nc/information/
-- Licence : Licence Ouverte v2.0 (Etalab), réutilisation libre avec mention de la source.
-- Extraction unique le 2026-12-08 par l'API v2.1. Transformations appliquées : docs/DATA-MODEL.md § 10.
-- Champs d'audit remplis par les valeurs par défaut de V1 (now(), 'system').

INSERT INTO city (name, insee_code, postal_code, province) VALUES
    ('Belep', '98801', '98811', 'NORD'),
    ('Boulouparis', '98802', '98812', 'SUD'),
    ('Bourail', '98803', '98870', 'SUD'),
    ('Canala', '98804', '98813', 'NORD'),
    ('Dumbéa', '98805', '98835', 'SUD'),
    ('Farino', '98806', '98881', 'SUD'),
    ('Hienghène', '98807', '98815', 'NORD'),
    ('Houaïlou', '98808', '98816', 'NORD'),
    ('L''Île-des-Pins', '98809', '98832', 'SUD'),
    ('Kaala-Gomen', '98810', '98817', 'NORD'),
    ('Koné', '98811', '98859', 'NORD'),
    ('Koumac', '98812', '98850', 'NORD'),
    ('La Foa', '98813', '98880', 'SUD'),
    ('Lifou', '98814', '98820', 'ILES_LOYAUTE'),
    ('Maré', '98815', '98828', 'ILES_LOYAUTE'),
    ('Moindou', '98816', '98819', 'SUD'),
    ('Le Mont-Dore', '98817', '98809', 'SUD'),
    ('Nouméa', '98818', '98800', 'SUD'),
    ('Ouégoa', '98819', '98821', 'NORD'),
    ('Ouvéa', '98820', '98814', 'ILES_LOYAUTE'),
    ('Païta', '98821', '98889', 'SUD'),
    ('Poindimié', '98822', '98822', 'NORD'),
    ('Ponérihouen', '98823', '98823', 'NORD'),
    ('Pouébo', '98824', '98824', 'NORD'),
    ('Pouembout', '98825', '98825', 'NORD'),
    ('Poum', '98826', '98826', 'NORD'),
    ('Poya Nord', '98827', '98827', 'NORD'),
    ('Poya Sud', '98827', '98827', 'SUD'),
    ('Sarraméa', '98828', '98882', 'SUD'),
    ('Thio', '98829', '98829', 'SUD'),
    ('Touho', '98830', '98831', 'NORD'),
    ('Voh', '98831', '98833', 'NORD'),
    ('Yaté', '98832', '98834', 'SUD'),
    ('Kouaoua', '98833', '98818', 'NORD');
