-- Création de la base de données

CREATE TABLE IF NOT EXISTS Users (
     user_type varchar(31) NOT NULL,
     id BIGSERIAL PRIMARY KEY,
     password varchar(255) DEFAULT NULL,
     username varchar(255) DEFAULT NULL,
     number varchar(255) DEFAULT NULL,
     token varchar(255) DEFAULT NULL UNIQUE,
     gitlab_token varchar(500) DEFAULT NULL,
     gitlab_username varchar(255) DEFAULT NULL
);

-- Insérer un utilisateur admin et root
-- Note: Le token GitLab doit être configuré dans la colonne 'token' pour que l'application puisse l'utiliser
-- Remplacez 'VOTRE_GITLAB_TOKEN_ICI' par votre vrai token GitLab (ex: glpat-...)
INSERT INTO Users (user_type, password, username, number, token, gitlab_token, gitlab_username) VALUES
('Teacher', 'ee26b0dd4af7e749aa1a8ee3c10ae9923f618980772e473f8819a5d4940e0db27ac185f8a0e1d5f84f88bc887fd67b143732c304cc5fa9ad8e6f57f50028a8ff', 'test', NULL, 'testtoken', NULL, NULL),
('Teacher', '2e7a6da42cf3171444a64824700221bf50c6926bd334e403b54d8ef05645ebec10eeb51c22bcf2c950e00a3d25797d7ce69a2237d4d5c4d60c95937582af666d', 'admin', NULL, 'glpat-G-TAs3GHQn2UAaSytmi8e286MQp1OjEH.01.0w17xnusn', 'glpat-G-TAs3GHQn2UAaSytmi8e286MQp1OjEH.01.0w17xnusn', 'root'),
('Teacher', '2e7a6da42cf3171444a64824700221bf50c6926bd334e403b54d8ef05645ebec10eeb51c22bcf2c950e00a3d25797d7ce69a2237d4d5c4d60c95937582af666d', 'root', NULL, 'glpat-G-TAs3GHQn2UAaSytmi8e286MQp1OjEH.01.0w17xnusn', 'glpat-G-TAs3GHQn2UAaSytmi8e286MQp1OjEH.01.0w17xnusn', 'root')
ON CONFLICT (username) DO NOTHING;


CREATE TABLE IF NOT EXISTS UserRole (
  id BIGSERIAL PRIMARY KEY,
  role varchar(255) DEFAULT NULL UNIQUE
);

-- Déchargement des données de la table UserRole
INSERT INTO UserRole (role) VALUES
('ADMIN'),
('STUDENT'),
('TEACHER')
ON CONFLICT (role) DO NOTHING;

CREATE TABLE IF NOT EXISTS users_roles (
  user_id bigint NOT NULL,
  role_id bigint NOT NULL,
  PRIMARY KEY (user_id, role_id),
  FOREIGN KEY (role_id) REFERENCES UserRole (id),
  FOREIGN KEY (user_id) REFERENCES Users (id)
);

-- Déchargement des données de la table users_roles
INSERT INTO users_roles (user_id, role_id) VALUES
(2, 2),  -- admin: STUDENT
(2, 1),  -- admin: ADMIN
(2, 3),  -- admin: TEACHER
(1, 2),  -- test: STUDENT
(3, 1),  -- root: ADMIN
(3, 3);  -- root: TEACHER

