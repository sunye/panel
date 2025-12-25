# Configuration GitLab Local - Guide Rapide

## Problème Résolu
✅ Le token GitLab ne change plus à chaque redémarrage !

## Solution Implémentée

### 1. Token Fixe Configuré
- **Token:** `glpat-panel-dev-token-2025`
- **Validité:** 365 jours
- **Scopes:** api, read_repository, write_repository, read_user, sudo, write_user

### 2. Configuration GitLab
- **URL:** http://localhost:8080
- **Username:** root
- **Password:** Password123!

## Utilisation

### Première Configuration (une seule fois)

1. **Démarrer GitLab:**
   ```bash
   docker compose up -d gitlab
   ```

2. **Attendre que GitLab soit prêt (2-3 minutes):**
   ```bash
   # Vérifier le statut
   docker logs panel_gitlab -f
   # Attendre le message "gitlab Reconfigured!"
   ```

3. **Configurer le token:**
   ```bash
   ./setup-gitlab-token.sh
   ```

4. **Se connecter à GitLab:**
   - Ouvrir http://localhost:8080
   - Username: `root`
   - Password: `Password123!`

### Utilisation Quotidienne

Une fois configuré, vous n'avez plus besoin de refaire ces étapes !

Le token `glpat-panel-dev-token-2025` est:
- ✅ Déjà configuré dans `application-local.properties`
- ✅ Persisté dans les volumes Docker
- ✅ Valide pendant 1 an

## Démarrage de l'Application

```bash
# Démarrer toute l'application
./start-all.sh

# Ou manuellement:
docker compose up -d db gitlab
cd panel-backend && ./mvnw quarkus:dev -Dquarkus.profile=local &
cd panel-frontend && ng serve
```

## Test de la Création de Projet

1. Accéder à: http://localhost:4200/create-project (ou le port affiché)
2. Remplir le formulaire de création de projet
3. Les projets seront créés dans GitLab sur http://localhost:8080

## Vérification dans GitLab

Après avoir créé un projet via l'application:

1. Aller sur http://localhost:8080
2. Se connecter si nécessaire (root / Password123!)
3. Voir les groupes et projets créés automatiquement

## Dépannage

### Le token ne fonctionne pas

Recréez-le:
```bash
./setup-gitlab-token.sh
```

### GitLab ne démarre pas

Vérifier les logs:
```bash
docker logs panel_gitlab
```

### GitLab est lent

C'est normal au premier démarrage. Attendez quelques minutes.

### Réinitialiser complètement GitLab

```bash
# ATTENTION: Ceci supprime toutes les données!
docker compose down
docker volume rm panel_gitlab_data panel_gitlab_config panel_gitlab_logs
docker compose up -d gitlab
# Attendre 2-3 minutes puis:
./setup-gitlab-token.sh
```

## Avantages de Cette Configuration

✅ **Token permanent** - Ne change plus à chaque redémarrage
✅ **Mot de passe root fixe** - Toujours Password123!
✅ **Données persistées** - Volumes Docker conservent tout
✅ **Configuration automatique** - Un script pour tout configurer
✅ **Backend pré-configuré** - Token déjà dans application-local.properties

## Notes Importantes

- Le token `glpat-panel-dev-token-2025` est pour **développement uniquement**
- Ne pas utiliser ce token en production
- Le mot de passe root est simple pour faciliter le développement local
- Les données GitLab sont dans les volumes Docker et persistent entre redémarrages
