INSERT INTO categories (name) VALUES
('Campus'),
('Recherche'),
('Vie etudiante'),
('Evenements');

INSERT INTO articles (title, content, category_id, published_at) VALUES
('Rentree academique a Polytech', 'La rentree academique marque le debut des activites pedagogiques. Les etudiants sont accueillis par les responsables de departement et recoivent les informations utiles pour organiser leur semestre.', 1, TIMESTAMP '2026-03-02 09:00:00'),
('Un projet de recherche presente par les etudiants', 'Une equipe d etudiants a presente un prototype autour de la gestion intelligente de donnees. Le projet met en avant le travail d equipe, la conception logicielle et la validation progressive des resultats.', 2, TIMESTAMP '2026-03-05 10:30:00'),
('Journee d integration des nouveaux etudiants', 'Les nouveaux etudiants ont participe a une journee d integration. Les activites ont permis de presenter les clubs, les laboratoires et les services administratifs de l ecole.', 3, TIMESTAMP '2026-03-07 15:20:00'),
('Conference sur les architectures logicielles', 'Une conference a ete organisee autour des architectures logicielles modernes. Les intervenants ont insiste sur la separation des couches, la qualite du code et la documentation des services.', 4, TIMESTAMP '2026-03-10 11:00:00'),
('Atelier pratique sur les services web', 'Les participants ont travaille sur des exemples de services REST et SOAP. L objectif etait de comprendre comment exposer des fonctionnalites metier a d autres applications.', 4, TIMESTAMP '2026-03-12 14:00:00'),
('Publication des resultats de semestre', 'Les resultats du semestre sont disponibles sur les plateformes internes. Les etudiants peuvent consulter leurs notes et contacter leurs responsables pedagogiques en cas de besoin.', 1, TIMESTAMP '2026-03-14 08:45:00');

INSERT INTO users (username, password, full_name, enabled) VALUES
('admin', '$2y$05$C3IUQa/QZnsshxVHm.kvxOOgFnri2Kz0CqEc3OrKmioCmfaA8NCO.', 'Administrateur', TRUE),
('editor', '$2y$05$HWj7tDnbyTS.WlIbnvbtP.LUTsaJGL.4N2c4H4Cl6DF//5RdzH.3G', 'Editeur', TRUE);

INSERT INTO user_roles (user_id, role) VALUES
(1, 'ADMIN'),
(1, 'EDITOR'),
(2, 'EDITOR');

INSERT INTO auth_tokens (token_value, label, active, created_at) VALUES
('token-demo-soap-123456', 'Jeton de demonstration', TRUE, TIMESTAMP '2026-03-01 08:00:00');
