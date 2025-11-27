# Guide de Test - Configuration Token GitLab

## Vue d'ensemble
Ce guide explique comment tester la fonctionnalité de configuration du token GitLab personnel pour les enseignants.

## Prérequis

### 1. Services en cours d'exécution
```bash
# Démarrer tous les services
./start-all.sh

# Vérifier que tout fonctionne
docker ps  # GitLab et PostgreSQL doivent être actifs
```

### 2. Base de données mise à jour
```bash
# Si base de données existante, appliquer la migration
docker exec -i panel-db-1 psql -U panel_user -d panel_db < panel-backend/src/main/resources/migration_add_gitlab_token.sql

# OU créer une nouvelle base de données
docker compose down -v
docker compose up -d db
# Attendre 10 secondes
docker exec -i panel-db-1 psql -U panel_user -d panel_db < panel-backend/src/main/resources/init_postgre.sql
```

### 3. Backend démarré
```bash
cd panel-backend
./mvnw quarkus:dev
# Le backend doit tourner sur http://localhost:8082
```

### 4. Frontend démarré
```bash
cd panel-frontend
npm start
# Le frontend doit tourner sur http://localhost:4200
```

## Étapes de Test

### Étape 1: Créer un token GitLab

1. **Accéder à GitLab**
   - Ouvrir: http://localhost:8080
   - Attendre 2-3 minutes si GitLab vient de démarrer
   - Se connecter avec: `root` / le mot de passe initial

2. **Créer un Personal Access Token**
   - Cliquer sur l'avatar en haut à droite → **Preferences**
   - Dans le menu de gauche → **Access Tokens**
   - Remplir le formulaire:
     - **Token name**: `Panel App Token`
     - **Expiration date**: Une date future (ex: dans 1 an)
     - **Scopes**: Cocher:
       - ✅ `api` (Accès complet à l'API)
       - ✅ `read_api` (Lecture de l'API)
       - ✅ `write_repository` (Écriture dans les dépôts)
   - Cliquer sur **Create personal access token**
   - **IMPORTANT**: Copier le token immédiatement (il commence par `glpat-...`)
   - Exemple: `glpat-xxxxxxxxxxxxxxxxxxxx`

### Étape 2: Se connecter au Frontend

1. **Accéder à l'application**
   - Ouvrir: http://localhost:4200
   - Se connecter avec un compte enseignant

2. **Créer un compte enseignant si nécessaire**
   ```bash
   # Via l'interface ou directement en base
   # Username: teacher1
   # Password: password123
   ```

### Étape 3: Configurer le Token dans le Profil

1. **Accéder à la page Profil**
   - Dans la navigation, cliquer sur **Profil** (ou aller à http://localhost:4200/profile)
   - Vous devriez voir la page "Profil Enseignant"

2. **Vérifier l'état initial**
   - Le statut devrait afficher: "Aucun token configuré" (alerte orange)
   - Le formulaire est vide

3. **Remplir le formulaire**
   - **Nom d'utilisateur GitLab**: `root` (ou votre username GitLab)
   - **Personal Access Token**: Coller le token copié précédemment (`glpat-...`)
   - Cliquer sur **Enregistrer le token**

4. **Vérifier le succès**
   - Un message vert devrait s'afficher: "Token GitLab enregistré avec succès !"
   - Le statut change à: "Token configuré ✓" (alerte verte)
   - Le champ du token est vidé pour la sécurité

### Étape 4: Vérifier en Base de Données

```bash
# Connexion à PostgreSQL
docker exec -it panel-db-1 psql -U panel_user -d panel_db

# Vérifier que le token est stocké
SELECT username, gitlab_username, 
       SUBSTRING(gitlab_token, 1, 10) || '...' as token_preview
FROM users 
WHERE username = 'teacher1';

# Sortir
\q
```

**Résultat attendu:**
```
 username  | gitlab_username | token_preview
-----------+-----------------+---------------
 teacher1  | root            | glpat-xxxx...
```

### Étape 5: Tester les Endpoints Backend

#### 5.1 Obtenir la configuration GitLab
```bash
# Remplacer TOKEN par votre token JWT d'authentification
curl -X GET "http://localhost:8082/api/users/teacher1/gitlab-config" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Résultat attendu:**
```json
{
  "gitlabUsername": "root",
  "hasToken": "true"
}
```

#### 5.2 Mettre à jour le token
```bash
curl -X PUT "http://localhost:8082/api/users/teacher1/gitlab-token" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "gitlabToken": "glpat-nouveau-token",
    "gitlabUsername": "root"
  }'
```

**Résultat attendu:**
```json
{
  "message": "GitLab token updated successfully"
}
```

### Étape 6: Tester la Création de Projet avec Token Personnel

1. **Accéder à la création de projet**
   - Aller sur http://localhost:4200/create-project

2. **Remplir le formulaire**
   - Étape 1: Informations du projet
   - Étape 2: Formation des groupes
   - Étape 3: Options avancées
     - **IMPORTANT**: Ne PAS cocher "Utiliser mon token GitLab personnel"
     - Le backend utilisera automatiquement votre token depuis la base de données

3. **Créer le projet**
   - Valider le formulaire
   - Le backend devrait récupérer votre token depuis la base de données
   - Le projet GitLab sera créé avec votre compte

## Tests de Cas Limites

### Test 1: Token manquant
1. Se connecter avec un compte sans token GitLab configuré
2. Essayer de créer un projet
3. **Attendu**: Erreur explicite demandant de configurer le token

### Test 2: Token invalide
1. Configurer un token invalide (ex: `glpat-invalid-token`)
2. Essayer de créer un projet
3. **Attendu**: Erreur d'authentification GitLab

### Test 3: Mise à jour du token
1. Configurer un premier token
2. Aller sur la page profil
3. Modifier le nom d'utilisateur et le token
4. **Attendu**: Les modifications sont sauvegardées

### Test 4: Token expiré
1. Créer un token avec une date d'expiration courte
2. Attendre l'expiration
3. Essayer de créer un projet
4. **Attendu**: Erreur demandant de renouveler le token

## Vérifications de Sécurité

### ✅ Le token n'est jamais affiché
- Une fois enregistré, le token n'est plus visible dans l'interface
- Seul le statut "Token configuré" est affiché

### ✅ Le token est stocké en base de données
- Pas dans localStorage ou sessionStorage côté client
- Seulement accessible via l'API backend authentifiée

### ✅ Communication sécurisée
- Les requêtes utilisent HTTPS (en production)
- Le token JWT est requis pour toutes les opérations

## Résolution de Problèmes

### Problème: "Cannot find module AuthService"
```bash
# Vérifier que le service existe
ls panel-frontend/src/app/services/auth.service.ts

# Si manquant, il faut le créer ou adapter le code
```

### Problème: "User not found" lors de la requête
```bash
# Vérifier que l'utilisateur existe
docker exec -it panel-db-1 psql -U panel_user -d panel_db -c "SELECT username FROM users;"
```

### Problème: La page profil est vide
1. Ouvrir la console du navigateur (F12)
2. Vérifier les erreurs JavaScript
3. Vérifier que le backend répond:
   ```bash
   curl http://localhost:8082/api/users/teacher1/gitlab-config
   ```

### Problème: GitLab n'accepte pas le token
1. Vérifier que le token a les bons scopes
2. Vérifier que le token n'est pas expiré
3. Tester le token directement:
   ```bash
   curl -H "PRIVATE-TOKEN: glpat-xxxx" http://localhost:8080/api/v4/user
   ```

## Prochaines Étapes

Une fois cette fonctionnalité testée, vous pourrez:

1. **Modifier ProjectEvaluationService** pour utiliser le token de l'utilisateur
2. **Tester la création complète de projet** avec les tokens personnels
3. **Implémenter la gestion des erreurs** si le token est invalide/expiré
4. **Ajouter une interface pour renouveler le token** facilement

## Fichiers Modifiés

### Backend
- ✅ `Users.java` - Ajout des champs `gitlabToken` et `gitlabUsername`
- ✅ `UserController.java` - Endpoints `/gitlab-token` et `/gitlab-config`
- ✅ `UsersService.java` - Interface pour gestion token GitLab
- ✅ `UsersServiceImpl.java` - Implémentation des méthodes
- ✅ `init_postgre.sql` - Schéma avec nouveaux champs
- ✅ `migration_add_gitlab_token.sql` - Migration pour bases existantes

### Frontend
- ✅ `user-profile.service.ts` - Service pour API profil
- ✅ `profile.component.ts` - Logique du composant profil
- ✅ `profile.component.html` - Interface utilisateur
- ✅ `app.routes.ts` - Route `/profile` configurée

## Commandes Rapides

```bash
# Tout démarrer
./start-all.sh

# Vérifier les services
docker ps
curl http://localhost:8082/q/health
curl http://localhost:8080/-/health

# Voir les logs backend
cd panel-backend && ./mvnw quarkus:dev

# Voir les logs frontend
cd panel-frontend && npm start

# Accéder à la base de données
docker exec -it panel-db-1 psql -U panel_user -d panel_db
```

---

**Note**: Ce guide suppose que vous avez déjà configuré GitLab et créé un mot de passe root initial. Si GitLab vient d'être installé, le premier accès vous demandera de définir un mot de passe.
