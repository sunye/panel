-- Utiliser la base de données `test`
USE test;

-- Créer une table `users` si elle n'existe pas
CREATE TABLE IF NOT EXISTS `Users` (
     `user_type` varchar(31) NOT NULL,
     `id` bigint NOT NULL,
     `password` varchar(255) DEFAULT NULL,
     `username` varchar(255) DEFAULT NULL,
     `number` varchar(255) DEFAULT NULL,
     `token` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Insérer un utilisateur admin
INSERT INTO `Users` (`user_type`, `id`, `password`, `username`, `number`, `token`) VALUES
('Teacher', 1, 'ee26b0dd4af7e749aa1a8ee3c10ae9923f618980772e473f8819a5d4940e0db27ac185f8a0e1d5f84f88bc887fd67b143732c304cc5fa9ad8e6f57f50028a8ff', 'test', NULL, 'testtoken'),
('Teacher', 2, 'ee26b0dd4af7e749aa1a8ee3c10ae9923f618980772e473f8819a5d4940e0db27ac185f8a0e1d5f84f88bc887fd67b143732c304cc5fa9ad8e6f57f50028a8ff', 'admin', NULL, 'admintoken');

ALTER TABLE `Users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK23y4gd49ajvbqgl3psjsvhff6` (`username`),
  ADD UNIQUE KEY `UKoj1f73fdb8md7t8rx87hfllk6` (`number`),
  ADD UNIQUE KEY `UK1twfte7c4mw2v8i6scdetqsl6` (`token`);


ALTER TABLE `Users`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

COMMIT;

CREATE TABLE IF NOT EXISTS `UserRole` (
  `id` bigint NOT NULL,
  `role` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `UserRole`
--

INSERT INTO `UserRole` (`id`, `role`) VALUES
(1, 'ADMIN'),
(3, 'STUDENT'),
(2, 'TEACHER');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `UserRole`
--
ALTER TABLE `UserRole`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKa2shm4fx4ubol078nk8txb6jy` (`role`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `UserRole`
--
ALTER TABLE `UserRole`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;
COMMIT;

CREATE TABLE IF NOT EXISTS `users_roles` (
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `users_roles`
--

INSERT INTO `users_roles` (`user_id`, `role_id`) VALUES
(1, 2),
(1, 1);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `users_roles`
--
ALTER TABLE `users_roles`
  ADD KEY `FKcs43lvsxsns3ot1fn9quodisv` (`role_id`),
  ADD KEY `FKd7cnvrrg9medric9br3dty68` (`user_id`);

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `users_roles`
--
ALTER TABLE `users_roles`
  ADD CONSTRAINT `FKcs43lvsxsns3ot1fn9quodisv` FOREIGN KEY (`role_id`) REFERENCES `UserRole` (`id`),
  ADD CONSTRAINT `FKd7cnvrrg9medric9br3dty68` FOREIGN KEY (`user_id`) REFERENCES `Users` (`id`);
COMMIT;

