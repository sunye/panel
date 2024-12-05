# Utiliser l'image officielle de MySQL
FROM mysql:latest

# Configurer les variables d'environnement pour MySQL
ENV MYSQL_ROOT_PASSWORD=Password
ENV MYSQL_DATABASE=test_db

# Exposer le port MySQL
EXPOSE 3306

# Copier le script SQL d'initialisation dans l'image
COPY init_db.sql /docker-entrypoint-initdb.d/

# Commande par défaut pour démarrer MySQL
CMD ["mysqld"]