FROM postgres:14.15-alpine

EXPOSE 5432

ENV POSTGRES_USER=root
ENV POSTGRES_PASSWORD=root
ENV POSTGRES_DB=test

COPY init_postgre.sql /docker-entrypoint-initdb.d/init.sql
