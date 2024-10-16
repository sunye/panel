#!/bin/bash

# Fonction pour stop Quarkus
stop_quarkus() {
    echo "Stopping Quarkus..."
    kill $QUARKUS_PID
    wait $QUARKUS_PID 2>/dev/null
}

# Fonction pour stop Angular
stop_angular() {
    echo "Stopping Angular..."
    kill $ANGULAR_PID
    wait $ANGULAR_PID 2>/dev/null
}

# Lancer l'application Quarkus
echo "Starting Quarkus..."
cd backend-quarkus
./mvnw quarkus:dev &
QUARKUS_PID=$!  # Sauvegarder l'ID du processus Quarkus


# Lancer l'application Angular
echo "Starting Angular..."
cd ../front_exemple
ng serve --open &
ANGULAR_PID=$!  # Sauvegarder l'ID du processus Angular

# Gestion de Ctrl+C pour stopper les deux processus
trap "echo 'Received Ctrl+C, stopping processes...'; stop_quarkus; stop_angular; exit 0" SIGINT


# Attendre que les deux processus soient terminés
wait