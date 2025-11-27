# Guide de Démarrage Rapide - UC1 Create Project

## 🚀 Démarrage Rapide

### Prérequis
- Node.js et npm installés
- Backend Quarkus démarré sur le port 8082
- Base de données configurée

### 1. Installation des Dépendances (si ce n'est pas déjà fait)

```bash
cd panel-frontend
npm install
```

### 2. Démarrer le Frontend

```bash
npm start
# ou
ng serve
```

Le frontend sera accessible sur : `http://localhost:4200`

### 3. Accéder au Composant de Création de Projet

**URL directe :** `http://localhost:4200/create-project`

Ou ajoutez un lien dans la navigation (voir section suivante).

## 📝 Ajout Rapide du Lien de Navigation

### Option Simple - Ajout dans Home Component

Ouvrez `/panel-frontend/src/app/home/home.component.html` et ajoutez :

```html
<!-- Après le bouton "Créer une nouvelle UE" (ligne ~12) -->
<button 
  *ngIf="userRole === 'TEACHER' || userRole === 'ADMIN'"
  routerLink="/create-project" 
  type="button" 
  class="btn btn-primary d-flex align-items-center mb-3 ms-2">
  <i class="bi bi-folder-plus me-2"></i> 
  Créer un Projet de Développement
</button>
```

**Note :** Assurez-vous que `userRole` est défini dans le composant ou utilisez simplement :

```html
<button 
  routerLink="/create-project" 
  type="button" 
  class="btn btn-primary d-flex align-items-center mb-3">
  <i class="bi bi-folder-plus me-2"></i> 
  Créer un Projet de Développement
</button>
```

## 🧪 Test Rapide

### Scénario de Test Minimal

1. **Connectez-vous** en tant qu'enseignant (ou admin)
2. **Accédez** à `/create-project`
3. **Étape 1 :**
   - Titre : "Mon Premier Projet"
   - Module : Sélectionner un module existant avec des étudiants
   - Dates : Garder les dates par défaut
   - Cliquer sur "Suivant"
4. **Étape 2 :**
   - Mode : Laisser "Aléatoire"
   - Taille : 2 étudiants par groupe
   - Cliquer sur "Suivant"
5. **Étape 3 :**
   - Ne pas activer le fork (pour un premier test)
   - Cliquer sur "Créer le projet"
6. **Vérifier** le message de succès et les détails du projet créé

## 🔧 Configuration du Backend (si nécessaire)

Si le backend n'est pas déjà configuré pour GitLab, vous devrez :

1. Configurer les credentials GitLab dans `application.properties`
2. S'assurer que l'endpoint `/api/labEvaluations/with-groups` fonctionne

## 📋 Checklist de Vérification

Avant de tester :

- [ ] Frontend démarré (`npm start`)
- [ ] Backend démarré (port 8082)
- [ ] Au moins un module d'enseignement existe en base de données
- [ ] Le module contient au moins 2 étudiants
- [ ] GitLab est accessible (si vous testez la création réelle des projets)

## 🐛 Dépannage Rapide

### Erreur : "Impossible de charger les modules d'enseignement"
**Solution :** Vérifier que le backend est démarré et accessible sur `http://localhost:8082`

### Erreur : "Le module doit contenir au moins un étudiant"
**Solution :** Ajouter des étudiants au module via l'interface d'administration ou la base de données

### Erreur CORS
**Solution :** Vérifier la configuration CORS dans le backend Quarkus (`application.properties`)

### Le composant ne s'affiche pas
**Solution :** 
1. Vérifier que la route est bien ajoutée dans `app.routes.ts`
2. Vérifier la console du navigateur pour les erreurs
3. S'assurer que l'utilisateur a le rôle TEACHER ou ADMIN

## 🎯 Fonctionnement Attendu

Après avoir cliqué sur "Créer le projet", le système devrait :

1. ✅ Créer une nouvelle évaluation en base de données
2. ✅ Former les groupes d'étudiants (selon le mode choisi)
3. ✅ Créer un groupe GitLab
4. ✅ Créer les projets GitLab pour chaque groupe
5. ✅ Assigner les permissions (enseignant = owner, étudiants = developers)
6. ✅ Afficher la page de confirmation avec les détails

## 📚 Documentation Complète

Pour plus de détails, consultez :

- **`IMPLEMENTATION_UC1_FRONTEND.md`** - Documentation technique complète
- **`INTEGRATION_NAVIGATION.md`** - Guide d'intégration dans la navigation
- **`UC1_IMPLEMENTATION_SUMMARY.md`** - Résumé de l'implémentation

## 💡 Astuces

### Test Sans GitLab

Si GitLab n'est pas configuré, le backend devrait retourner une erreur. Pour tester uniquement le frontend :

1. Commentez temporairement l'appel HTTP dans le composant
2. Simulez une réponse de succès :

```typescript
// Dans createProject() du composant
// Remplacer :
this.http.post('http://localhost:8082/api/labEvaluations/with-groups', requestBody)
  .subscribe({...})

// Par (temporairement) :
of({
  evaluationName: this.projectName,
  teachingUnitName: this.selectedTeachingUnit,
  groupsCreated: Math.ceil(this.students.length / this.groupSize),
  gitlabGroupUrl: 'https://gitlab.com/test-group'
}).subscribe({...})
```

N'oubliez pas d'importer `of` depuis `rxjs` : `import { of } from 'rxjs';`

### Tests Unitaires

Pour exécuter les tests unitaires :

```bash
npm test
# ou
ng test
```

## 🎉 Prêt !

Vous êtes maintenant prêt à utiliser la fonctionnalité de création de projet !

Pour toute question ou problème, consultez la documentation complète ou vérifiez les logs du backend.
