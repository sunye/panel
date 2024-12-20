FROM mysql:latest

EXPOSE 3306

ENV MYSQL_ROOT_PASSWORD=root
ENV MYSQL_DATABASE=test

COPY init_mysql.sql /docker-entrypoint-initdb.d/init.sql

CMD ["mysqld"]