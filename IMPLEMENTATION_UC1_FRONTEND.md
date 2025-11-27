# Implémentation du Use Case UC1 : Créer un projet

## Vue d'ensemble

Ce document décrit l'implémentation frontend du cas d'utilisation UC1 qui permet à un enseignant de créer un nouveau projet de développement avec formation des groupes d'étudiants et création automatique des projets GitLab.

## Use Case UC1

**Acteur principal :** L'enseignant

**Pré-conditions :** Le module d'enseignement existe et contient un ensemble d'étudiants

### Scénario nominal

1. L'enseignant crée un nouveau projet de développement et spécifie un titre, le module d'enseignement, la taille des groupes d'étudiants et le mode de création des groupes (aléatoire ou manuellement)

2. L'enseignant forme les groupes de projet

3. Le système crée un nouveau groupe dans GitLab

4. Le système crée des projets à l'intérieur de ce groupe, autant de projets que de groupes d'étudiants, ajoute l'enseignant comme _propriétaire_ du projet et ajoute les membres du groupe comme _développeurs_.

### Questions ouvertes

- Support de la création à partir d'une bifurcation (fork) - **Implémenté** ✅

## Architecture Frontend

### Composant Principal : `CreateProjectComponent`

**Localisation :** `/panel-frontend/src/app/create-project/`

**Fichiers :**
- `create-project.component.ts` - Logique du composant
- `create-project.component.html` - Template HTML
- `create-project.component.css` - Styles CSS

### Fonctionnalités Implémentées

#### 1. Interface Multi-Étapes

Le composant utilise un formulaire en 4 étapes avec indicateur de progression :

- **Étape 1 : Informations du projet**
  - Titre du projet
  - Sélection du module d'enseignement
  - Dates de début et de fin
  - Affichage du nombre d'étudiants dans le module

- **Étape 2 : Formation des groupes**
  - Mode aléatoire : Spécification de la taille des groupes
  - Mode manuel : Création interactive des groupes avec sélection des étudiants

- **Étape 3 : Options avancées**
  - Option pour créer à partir d'une bifurcation (fork)
  - Spécification de l'ID du projet de référence GitLab

- **Étape 4 : Confirmation**
  - Affichage du succès
  - Détails du projet créé
  - Liens vers le groupe GitLab créé

#### 2. Modes de Création des Groupes

##### Mode Aléatoire (RANDOM)
- L'enseignant spécifie simplement la taille des groupes
- Le système calcule et affiche le nombre de groupes qui seront créés
- Les étudiants sont automatiquement répartis par le backend

##### Mode Manuel (MANUAL)
- Interface interactive pour créer des groupes
- Sélection visuelle des étudiants avec checkboxes
- Gestion de la liste des étudiants disponibles
- Possibilité de modifier/supprimer des groupes avant validation
- Validation que tous les étudiants sont assignés

#### 3. Validation et Gestion d'Erreurs

- Validation à chaque étape avant de continuer
- Messages d'erreur contextuels et clairs
- Vérification des dates (date de fin > date de début)
- Vérification que le module contient au moins un étudiant
- Vérification que tous les étudiants sont assignés en mode manuel

#### 4. Intégration Backend

Le composant communique avec l'endpoint backend :

```typescript
POST http://localhost:8082/api/labEvaluations/with-groups
```

**Corps de la requête :**
```json
{
  "name": "string",
  "startDate": "YYYY-MM-DD",
  "endDate": "YYYY-MM-DD",
  "teachingUnitCode": "string",
  "groupSize": number,
  "groupCreationMode": "RANDOM" | "MANUAL",
  "referenceProjectId": number | null,
  "manualGroups": [
    {
      "groupName": "string",
      "studentUsernames": ["string"]
    }
  ],
  "teacherUsername": "string"
}
```

### Services Utilisés

#### TeachingUnitService
```typescript
getAllTeachingUnits(): Observable<any>
getTeachingUnitUsers(code: string): Observable<any>
```

#### LabEvaluationService
```typescript
createEvaluationWithGroups(request: any): Observable<any>
```

## Interface Utilisateur

### Design

- Interface moderne et intuitive avec Bootstrap 5
- Indicateur de progression visuel
- Animations fluides pour les transitions d'état
- Design responsive pour mobile et desktop
- Icônes Bootstrap Icons pour une meilleure UX

### Expérience Utilisateur

1. **Guidage pas à pas** : L'utilisateur est guidé à travers chaque étape
2. **Feedback immédiat** : Validation en temps réel et messages d'erreur clairs
3. **Flexibilité** : Possibilité de revenir en arrière pour modifier
4. **Transparence** : Indication claire de ce qui va se passer avant la création

## Routing

Route ajoutée dans `app.routes.ts` :

```typescript
{
  path: 'create-project',
  component: CreateProjectComponent,
  canActivate: [authGuard],
  data: { roles: ['TEACHER', 'ADMIN'] }
}
```

Accessible uniquement aux enseignants et administrateurs.

## Points Techniques Importants

### 1. Gestion de l'État
- Variables de state pour chaque étape
- Gestion de l'état de chargement
- Gestion des erreurs et succès

### 2. Validation Multi-Niveaux
- Validation au niveau de chaque étape
- Validation finale avant l'envoi
- Messages d'erreur contextuels

### 3. Manipulation des Données
- Copie des listes pour éviter les mutations
- Filtrage dynamique des étudiants disponibles
- Gestion des sélections multiples

### 4. Intégration Backend
- Utilisation des services Angular
- Gestion des réponses HTTP
- Formatage correct des données (dates, etc.)

## Utilisation

### Pour l'Enseignant

1. Naviguer vers `/create-project`
2. Remplir les informations du projet (Étape 1)
3. Choisir le mode de création des groupes et former les groupes (Étape 2)
4. Optionnellement, spécifier un projet de référence pour fork (Étape 3)
5. Confirmer la création
6. Le système crée automatiquement :
   - Un groupe GitLab
   - Les projets GitLab pour chaque groupe
   - Les permissions appropriées

### Navigation Post-Création

- **Voir tous les projets** : Retour à la liste des modules/projets
- **Créer un autre projet** : Réinitialiser le formulaire pour créer un nouveau projet

## Améliorations Futures Possibles

1. **Prévisualisation** : Afficher un résumé avant la création finale
2. **Import CSV** : Permettre l'import d'un fichier CSV pour la création manuelle des groupes
3. **Templates** : Sauvegarder des configurations de groupes comme templates
4. **Drag & Drop** : Interface drag & drop pour la formation manuelle des groupes
5. **Validation GitLab** : Vérifier la validité de l'ID du projet de référence avant la soumission
6. **Notifications** : Notifications en temps réel de la progression de la création

## Tests

### Tests Manuels Recommandés

- [ ] Création avec mode aléatoire
- [ ] Création avec mode manuel
- [ ] Création avec projet de référence (fork)
- [ ] Validation des dates
- [ ] Validation des groupes (tous les étudiants assignés)
- [ ] Gestion des erreurs (module sans étudiants, etc.)
- [ ] Navigation entre les étapes
- [ ] Responsive design sur mobile

## Dépendances

- Angular 18+
- Bootstrap 5
- Bootstrap Icons
- RxJS
- HttpClient Angular

## Conclusion

Cette implémentation fournit une interface complète et intuitive pour le use case UC1, permettant aux enseignants de créer facilement des projets de développement avec gestion automatique des groupes d'étudiants et intégration GitLab.
