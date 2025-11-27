# Gestion des Tokens GitLab par Enseignant

## Vue d'ensemble

Ce document décrit l'implémentation de la gestion personnalisée des tokens GitLab, permettant à chaque enseignant de configurer son propre token GitLab au lieu d'utiliser un token global partagé.

## Architecture

### Solution Implémentée : Authentification par Enseignant

Chaque enseignant stocke son propre token GitLab dans la base de données. Lorsqu'un projet est créé, le backend récupère le token de l'enseignant connecté pour créer les projets GitLab sous son compte.

## Modifications Backend

### 1. Base de données

#### Table `Users` - Nouvelles colonnes :
```sql
ALTER TABLE Users ADD COLUMN gitlab_token VARCHAR(500);
ALTER TABLE Users ADD COLUMN gitlab_username VARCHAR(255);
```

**Fichiers modifiés :**
- `panel-backend/src/main/resources/init_postgre.sql` - Script d'initialisation
- `panel-backend/src/main/resources/migration_add_gitlab_token.sql` - Script de migration

### 2. Entité JPA

**Fichier :** `panel-backend/src/main/java/capstone/core/entity/user/Users.java`

```java
@Column(name = "gitlab_token", length = 500)
private String gitlabToken;

@Column(name = "gitlab_username")
private String gitlabUsername;
```

### 3. Service Layer

**Fichier :** `panel-backend/src/main/java/capstone/core/service/UsersService.java`

Nouvelles méthodes :
```java
void updateGitLabToken(String username, String gitlabToken, String gitlabUsername);
Users findUserByUsername(String username);
```

**Implémentation :** `panel-backend/src/main/java/capstone/core/service/impl/UsersServiceImpl.java`

```java
@Override
@Transactional
public void updateGitLabToken(String username, String gitlabToken, String gitlabUsername) {
    Users user = usersRepository.findByUsername(username);
    if(user == null) {
        throw new UserNotFoundException(username);
    }
    user.setGitlabToken(gitlabToken);
    user.setGitlabUsername(gitlabUsername);
    usersRepository.persist(user);
}
```

### 4. API REST Endpoints

**Fichier :** `panel-backend/src/main/java/capstone/controller/UserController.java`

#### Mettre à jour le token GitLab
```
PUT /api/users/{username}/gitlab-token
Content-Type: application/json

{
  "gitlabToken": "glpat-xxxxxxxxxxxxxxxxxxxx",
  "gitlabUsername": "nom_utilisateur_gitlab"
}
```

**Réponse succès :**
```json
{
  "message": "GitLab token updated successfully"
}
```

#### Obtenir la configuration GitLab
```
GET /api/users/{username}/gitlab-config
```

**Réponse :**
```json
{
  "gitlabUsername": "nom_utilisateur_gitlab",
  "hasToken": "true"
}
```

**Rôles autorisés :** `TEACHER`, `ADMIN`

## Modifications Frontend

### 1. Service Angular

**Fichier :** `panel-frontend/src/app/services/user-profile.service.ts`

```typescript
export interface GitLabConfig {
  gitlabUsername: string | null;
  hasToken: string;
}

export interface UpdateGitLabTokenRequest {
  gitlabToken: string;
  gitlabUsername: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserProfileService {
  getGitLabConfig(username: string): Observable<GitLabConfig>
  updateGitLabToken(username: string, gitlabToken: string, gitlabUsername: string): Observable<any>
}
```

### 2. Composant Profil

**Fichiers :**
- `panel-frontend/src/app/profile/profile.component.ts`
- `panel-frontend/src/app/profile/profile.component.html`
- `panel-frontend/src/app/profile/profile.component.css`

**Fonctionnalités :**
- Affichage du statut du token (configuré ou non)
- Formulaire pour saisir le nom d'utilisateur GitLab et le token
- Instructions pour obtenir un token GitLab
- Messages de succès/erreur
- Sécurité : le token n'est jamais affiché après sauvegarde

### 3. Routing

**Fichier :** `panel-frontend/src/app/app.routes.ts`

```typescript
{
  path: 'profile',
  component: ProfileComponent,
  canActivate: [authGuard],
  data: { roles: ['TEACHER', 'ADMIN'] },
}
```

**URL :** `http://localhost:4200/profile`

## Flux d'utilisation

### 1. Configuration initiale du token

1. L'enseignant se connecte à l'application
2. Il accède à la page **Profil** (`/profile`)
3. Il se connecte à GitLab (http://localhost:8080)
4. Dans GitLab : **Preferences → Access Tokens**
5. Il crée un nouveau token avec les permissions :
   - `api`
   - `read_api`
   - `write_repository`
6. Il copie le token et retourne sur la page Profil
7. Il saisit :
   - Son nom d'utilisateur GitLab
   - Le token copié
8. Il clique sur "Enregistrer le token"
9. Le token est stocké de manière sécurisée dans la base de données

### 2. Création de projet avec token personnel

1. L'enseignant crée un projet via `/create-project`
2. Le backend récupère automatiquement le token GitLab de l'enseignant
3. Les projets GitLab sont créés sous le compte de l'enseignant
4. L'attribution et les permissions sont correctes dans GitLab

## Sécurité

### Stockage du token
- Le token est stocké en base de données dans la colonne `gitlab_token`
- Longueur maximale : 500 caractères
- Le token n'est jamais exposé dans les réponses API (sauf indicateur `hasToken`)

### Transmission du token
- Le token est envoyé uniquement lors de la mise à jour
- Communication HTTPS recommandée en production
- Le token est effacé du formulaire après sauvegarde

### Contrôle d'accès
- Seuls les utilisateurs avec rôle `TEACHER` ou `ADMIN` peuvent configurer un token
- Chaque utilisateur ne peut modifier que son propre token
- Le backend vérifie l'existence de l'utilisateur avant toute modification

## Migration depuis token global

### Étape 1 : Appliquer la migration de base de données

```bash
# Se connecter à PostgreSQL
docker exec -it panel-db-1 psql -U panel -d panel

# Exécuter la migration
\i /docker-entrypoint-initdb.d/migration_add_gitlab_token.sql
```

Ou manuellement :
```sql
ALTER TABLE Users ADD COLUMN IF NOT EXISTS gitlab_token VARCHAR(500);
ALTER TABLE Users ADD COLUMN IF NOT EXISTS gitlab_username VARCHAR(255);
```

### Étape 2 : Configurer les tokens enseignants

Chaque enseignant doit :
1. Accéder à `/profile`
2. Configurer son token GitLab personnel

### Étape 3 : Modifier le service de création de projet (TODO)

Le `ProjectEvaluationService` doit être modifié pour :
1. Récupérer le token de l'enseignant connecté au lieu du token global
2. Utiliser le token récupéré pour les appels API GitLab

**Fichier à modifier :** `panel-backend/src/main/java/capstone/core/service/impl/ProjectEvaluationServiceImpl.java`

```java
// Au lieu de :
@ConfigProperty(name = "gitlab.token")
String globalToken;

// Utiliser :
String teacherToken = currentUser.getGitlabToken();
```

## Tests

### Test manuel

1. **Configurer le token :**
   ```bash
   # Créer un token dans GitLab local (http://localhost:8080)
   # Se connecter en tant qu'enseignant
   # Accéder à /profile
   # Configurer le token
   ```

2. **Vérifier en base de données :**
   ```sql
   SELECT username, gitlab_username, 
          CASE WHEN gitlab_token IS NOT NULL THEN 'Configuré' ELSE 'Non configuré' END as token_status
   FROM Users 
   WHERE username = 'nom_enseignant';
   ```

3. **Tester la récupération :**
   ```bash
   curl -X GET http://localhost:8082/api/users/nom_enseignant/gitlab-config \
     -H "Authorization: Bearer YOUR_JWT_TOKEN"
   ```

4. **Tester la mise à jour :**
   ```bash
   curl -X PUT http://localhost:8082/api/users/nom_enseignant/gitlab-token \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN" \
     -d '{
       "gitlabToken": "glpat-xxxxxxxxxxxxxxxxxxxx",
       "gitlabUsername": "nom_utilisateur"
     }'
   ```

## Prochaines étapes

1. ✅ Base de données mise à jour
2. ✅ Entités JPA modifiées
3. ✅ Services backend créés
4. ✅ Endpoints REST créés
5. ✅ Service frontend créé
6. ✅ Composant profil créé
7. ✅ Route ajoutée
8. ⏳ **TODO : Modifier `ProjectEvaluationService` pour utiliser le token de l'enseignant**
9. ⏳ **TODO : Ajouter un lien vers le profil dans la navigation**
10. ⏳ **TODO : Tests end-to-end**

## Avantages de cette solution

- ✅ **Attribution correcte** : Les projets GitLab sont créés sous le compte du bon enseignant
- ✅ **Permissions appropriées** : Chaque enseignant a les bonnes permissions sur ses projets
- ✅ **Isolation** : Les enseignants ne peuvent pas voir/modifier les projets des autres
- ✅ **Sécurité** : Pas de token partagé, chaque enseignant gère le sien
- ✅ **Traçabilité** : Les actions dans GitLab sont attribuées au bon utilisateur
- ✅ **Flexibilité** : Chaque enseignant peut révoquer/renouveler son token indépendamment

## Remarques importantes

- Le token GitLab doit avoir les permissions appropriées (`api`, `read_api`, `write_repository`)
- Un token expiré empêchera la création de projets - l'enseignant devra le renouveler
- En production, utiliser HTTPS pour protéger le token lors de la transmission
- Considérer un mécanisme de refresh automatique des tokens si GitLab le supporte
