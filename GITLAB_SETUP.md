# Configuration GitLab et GitLab Runner

## Démarrage des services

```bash
docker compose up -d
```

**Note:** Le premier démarrage de GitLab peut prendre 5-10 minutes. Soyez patient !

## Configuration initiale de GitLab

### 1. Accéder à GitLab

Ouvrez votre navigateur et allez sur : http://localhost:8080

** Message attendu pendant le démarrage :**
```
HTTP 502: Waiting for GitLab to boot
It can take up to a few minutes for GitLab to boot completely.
This page will automatically reload every 5 seconds.
```

**C'est normal !** GitLab prend 5-10 minutes pour démarrer. La page se rafraîchira automatiquement.

Vous pouvez suivre le démarrage avec :
```bash
docker logs panel_gitlab -f
```

GitLab sera prêt quand vous verrez une page de connexion au lieu du message 502.

### 2. Récupérer le mot de passe root initial

```bash
docker exec -it panel_gitlab grep 'Password:' /etc/gitlab/initial_root_password
```

**Connexion:**
- Username: `root`
- Password: (celui récupéré ci-dessus)

 **Important:** Changez ce mot de passe après la première connexion !

### 3. Ajouter l'entrée hosts (Optionnel mais recommandé)

Pour éviter les problèmes de résolution DNS :

```bash
sudo sh -c 'echo "127.0.0.1 gitlab.local" >> /etc/hosts'
```

## Configuration de GitLab Runner

###  Nouvelle Méthode depuis GitLab 16.x

Depuis GitLab 16.x, la méthode d'enregistrement a changé. On utilise maintenant des **authentication tokens** au lieu des registration tokens.

### 1. Créer un Runner dans GitLab UI

Dans GitLab (http://localhost:8080) :
1. Allez dans **Admin Area** (icône clé à molette en haut à droite)
2. Cliquez sur **CI/CD** → **Runners**
3. Cliquez sur **New instance runner** (bouton bleu)
4. Remplissez le formulaire :
   - **Tags** : `docker,panel`
   - **Run untagged jobs** :  Cochez cette option
   - **Description** : Panel Docker Runner
5. Cliquez sur **Create runner**

GitLab vous affichera une page avec une commande `gitlab-runner register` et un token commençant par `glrt-`.

### 2. Enregistrer le Runner (Méthode Interactive)

**Option 1 : Méthode Interactive (Recommandée pour débutants)**

```bash
# Entrer dans le container du runner
docker compose exec gitlab-runner /bin/bash

# Copier/coller la commande fournie par GitLab
# Elle ressemble à :
gitlab-runner register --url http://localhost:8080 --token glrt-VOTRE_TOKEN_ICI

# Répondre aux questions :
# - Executor: docker
# - Default Docker image: alpine:latest
# - (Laisser les autres options par défaut)
```

*

### 3. Vérifier que le Runner est actif

Dans GitLab :
1. Allez dans **Admin Area** → **CI/CD** → **Runners**
2. Vous devriez voir votre runner avec un point vert


# Configurer Git (si ce n'est pas déjà fait)
git config --global user.name "Votre Nom"
git config --global user.email "votre.email@example.com"

# Initialiser le repo (si pas déjà fait)
git init
git remote add origin http://gitlab.local:8080/root/panel.git

# Ajouter tous les fichiers
git add .
git commit -m "Initial commit"

# Pousser vers GitLab
git push -u origin main
```

## 🔧 Exemple de fichier .gitlab-ci.yml

Créez un fichier `.gitlab-ci.yml` à la racine de votre projet :

```yaml
stages:
  - build
  - test
  - deploy

variables:
  MAVEN_OPTS: "-Dmaven.repo.local=.m2/repository"

# Build Backend
build-backend:
  stage: build
  image: maven:3.8-eclipse-temurin-17-alpine
  script:
    - cd panel-backend
    - ./mvnw clean package -DskipTests
  artifacts:
    paths:
      - panel-backend/target/*.jar
    expire_in: 1 hour
  tags:
    - docker

# Build Frontend
build-frontend:
  stage: build
  image: node:18-alpine
  script:
    - cd panel-frontend
    - npm install
    - npm run build
  artifacts:
    paths:
      - panel-frontend/dist/
    expire_in: 1 hour
  tags:
    - docker

# Test Backend
test-backend:
  stage: test
  image: maven:3.8-eclipse-temurin-17-alpine
  script:
    - cd panel-backend
    - ./mvnw test
  tags:
    - docker

# Deploy (exemple)
deploy:
  stage: deploy
  script:
    - echo "Déploiement de l'application..."
    - docker compose up -d --build
  only:
    - main
  tags:
    - docker
```

## Commandes utiles

### Voir les logs

```bash
# Logs GitLab
docker logs panel_gitlab

# Logs GitLab Runner
docker logs panel_gitlab_runner

# Logs Backend
docker logs panel_backend

# Logs Frontend
docker logs panel_frontend

# Logs Database
docker logs panel_db
```

### Redémarrer les services

```bash
# Redémarrer tout
docker compose restart

# Redémarrer un service spécifique
docker compose restart gitlab
docker compose restart gitlab-runner
```

### Arrêter les services

```bash
docker compose down

# Arrêter et supprimer les volumes (supprime les données !)
docker compose down -v
```

## Ports utilisés

| Service | Port | URL |
|---------|------|-----|
| GitLab | 8080 | http://localhost:8080 |
| GitLab SSH | 2222 | ssh://git@localhost:2222 |
| Backend | 8082 | http://localhost:8082 |
| Frontend | 4200 | http://localhost:4200 |
| PostgreSQL | 5433 | localhost:5433 |

**Note:** Le port PostgreSQL est 5433 (et non 5432) car le port 5432 est déjà utilisé par votre installation PostgreSQL locale.

##  Dépannage

### GitLab ne démarre pas

```bash
# Vérifier les logs
docker logs panel_gitlab

# GitLab nécessite beaucoup de mémoire (au moins 4GB RAM recommandé)
```

### Le Runner ne se connecte pas

```bash
# Vérifier que GitLab est bien démarré
docker ps

# Vérifier les logs du runner
docker logs panel_gitlab_runner

# Re-enregistrer le runner si nécessaire
docker exec -it panel_gitlab_runner gitlab-runner unregister --all-runners
# Puis re-faites l'étape d'enregistrement
```

### Problème de réseau entre les conteneurs

Tous les services utilisent le réseau `networkCapstone`. Vérifiez qu'ils sont bien sur le même réseau :

```bash
docker network inspect panel_networkCapstone
```

