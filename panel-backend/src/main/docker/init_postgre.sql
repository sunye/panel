-- Création de la base de données

CREATE TABLE IF NOT EXISTS Users (
     user_type varchar(31) NOT NULL,
     id BIGSERIAL PRIMARY KEY,
     password varchar(255) DEFAULT NULL,
     username varchar(255) DEFAULT NULL,
     number varchar(255) DEFAULT NULL,
     token varchar(255) DEFAULT NULL UNIQUE
);

-- Insérer un utilisateur admin
INSERT INTO Users (user_type, password, username, number, token) VALUES
('Teacher', 'ee26b0dd4af7e749aa1a8ee3c10ae9923f618980772e473f8819a5d4940e0db27ac185f8a0e1d5f84f88bc887fd67b143732c304cc5fa9ad8e6f57f50028a8ff', 'test', NULL, 'testtoken'),
('Teacher', 'c7ad44cbad762a5da0a452f9e854fdc1e0e7a52a38015f23f3eab1d80b931dd472634dfac71cd34ebc35d16ab7fb8a90c81f975113d6c7538dc69dd8de9077ec', 'admin', NULL, 'admintoken');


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
(2, 2),
(2, 1),
(2, 3),
(1, 2);

