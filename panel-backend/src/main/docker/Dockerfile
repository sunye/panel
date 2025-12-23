FROM postgres:14.15-alpine

EXPOSE 5432

ENV POSTGRES_USER=root
ENV POSTGRES_PASSWORD=root
ENV POSTGRES_DB=test

# Copie le script d'initialisation SQL dans le dossier approprié pour qu'il soit exécuté lors de la création de la base de données
COPY init_postgre.sql /docker-entrypoint-initdb.d/init.sql
