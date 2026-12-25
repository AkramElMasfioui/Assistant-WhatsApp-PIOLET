# Assistant WhatsApp PIOLET

## 1. Présentation

**Assistant WhatsApp PIOLET** est un projet d'assistant intelligent conçu pour automatiser certaines interactions métier via WhatsApp.

Le projet regroupe deux cas d'utilisation :

- **PIOLET Order Assistant** : assistant de commande de matériaux de construction.
- **Medical Assistant** : assistant de transmission sécurisée de documents médicaux autorisés.

L'objectif est de combiner les capacités d'un modèle d'intelligence artificielle avec des règles métier contrôlées par le backend Java.

## 2. Objectifs du projet

### Assistant de commande

- Recevoir les messages des clients via WhatsApp.
- Comprendre les demandes en langage naturel.
- Identifier les produits et les quantités demandées.
- Appliquer les règles métier côté Java.
- Contrôler les prix, les quantités et les stocks côté backend.

**Principe important :** le modèle IA interprète les messages, mais les calculs et les décisions métier restent sous le contrôle du backend.

### Assistant médical

- Recevoir les documents médicaux envoyés via WhatsApp.
- Identifier le patient et la référence du document.
- Vérifier l'existence d'une prescription autorisée.
- Contrôler les conditions avant tout envoi.
- Transmettre le document uniquement lorsque les conditions sont satisfaites.
- Éviter les envois multiples grâce à un mécanisme de contrôle.

## 3. Architecture générale

Le schéma suivant présente une architecture simplifiée du projet.

```mermaid
flowchart TD
    A[Client WhatsApp] --> B[WhatsApp Cloud API]
    B --> C[Spring Boot Backend]
    C --> D[Webhook Controller]
    D --> E[Webhook Processor]
    E --> F[Assistant IA]
    E --> G[Order Assistant]
    E --> H[Medical Assistant]
    F --> G
    G --> I[Business Rules]
    H --> J[Prescription Verification]
    I --> K[PostgreSQL]
    J --> K
    G --> B
    H --> B
```

## 4. Technologies utilisées

| Domaine | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Intelligence artificielle | Spring AI, Gemini |
| API | REST API, WhatsApp Cloud API |
| Base de données | PostgreSQL |
| Persistance | Spring Data JPA |
| Migrations | Flyway |
| Tests | JUnit |
| Conteneurisation | Docker |
| Infrastructure | Terraform |
| CI/CD | GitHub Actions |
| Gestion de versions | Git, GitHub |

## 5. Structure du dépôt

```text
Assistant-WhatsApp-PIOLET/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── data/
│
├── medical-assistant/
│   └── README.md
│
├── piolet-order/
│   └── README.md
│
├── piolet-whats/
│   │
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/piolet/piolet_whats/
│   │   │   │       ├── ai/
│   │   │   │       ├── admin/
│   │   │   │       ├── config/
│   │   │   │       ├── order/
│   │   │   │       ├── whatsapp/
│   │   │   │       └── medical/
│   │   │   │           └── prescription/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── db/
│   │   │       │   └── migration/
│   │   │       └── templates/
│   │   │
│   │   └── test/
│   │
│   ├── infra/
│   ├── Dockerfile
│   ├── pom.xml
│   └── mvnw
│
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## 6. Configuration

Avant de lancer l'application, configurer les éléments suivants :

- Java 17.
- PostgreSQL.
- Les identifiants de connexion à la base de données.
- Les paramètres WhatsApp Cloud API.
- La clé API Gemini.

Les informations sensibles doivent être placées dans les variables d'environnement ou dans une configuration locale non versionnée.

Ne jamais publier les tokens, les clés API ou les mots de passe sur GitHub.

Le fichier `.env.example` sert de modèle de configuration.

## 7. Installation et démarrage

### Prérequis

- JDK 17
- Maven (ou Maven Wrapper)
- PostgreSQL
- Docker (pour la conteneurisation)
- Un compte Meta Developer pour WhatsApp Cloud API
- Une clé API Gemini

### Étape 1 : Cloner le dépôt

```powershell
git clone https://github.com/AkramElMasfioui/Assistant-WhatsApp-PIOLET.git
```

```powershell
cd Assistant-WhatsApp-PIOLET
```

### Étape 2 : Configurer PostgreSQL

Créer la base de données utilisée par l'application :

```sql
CREATE DATABASE piolet_db;
```

Configurer ensuite les paramètres de connexion dans l'environnement local.

### Étape 3 : Configurer les API

Configurer les variables nécessaires pour :

- WhatsApp Cloud API.
- Gemini API.
- PostgreSQL.

Ne pas intégrer les valeurs réelles des secrets dans le code source.

### Étape 4 : Compiler et tester

Depuis le dossier `piolet-whats` :

```powershell
.\mvnw.cmd clean test
```

Pour exécuter la vérification Maven complète :

```powershell
.\mvnw.cmd verify
```

### Étape 5 : Démarrer l'application

```powershell
.\mvnw.cmd spring-boot:run
```

Cette commande est prévue pour le démarrage local après configuration des dépendances et des variables d'environnement.

## 8. Tests et vérifications réalisés

Les vérifications suivantes ont été exécutées avec succès dans l'environnement de développement.

| Vérification | Résultat |
|---|---|
| Maven `clean test` | BUILD SUCCESS |
| Maven `verify` | BUILD SUCCESS |
| Construction de l'image Docker | Réussie |
| Démarrage du conteneur Docker | Vérifié |
| Endpoint `/actuator/health` | UP |
| Connexion PostgreSQL dans Docker | UP |
| `terraform init` | Réussi |
| `terraform fmt -check -recursive` | Réussi |
| `terraform validate` | Configuration valide |

### Vérification de santé

Endpoint :

```text
http://localhost:8080/actuator/health
```

Commande PowerShell :

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health |
ConvertTo-Json -Depth 5
```

Le statut global observé était `UP`, avec le composant PostgreSQL également `UP`.

### Construction Docker

Depuis la racine du dépôt :

```powershell
docker build -f piolet-whats/Dockerfile -t piolet-whats:phase11 .
```

Vérifier les conteneurs :

```powershell
docker ps -a
```

## 9. Intégration continue

Le projet contient un workflow GitHub Actions :

```text
.github/workflows/ci.yml
```

Il prévoit trois vérifications :

1. **Maven tests** : compilation et tests du backend.
2. **Terraform validation** : formatage et validation de l'infrastructure.
3. **Docker build** : construction de l'image Docker.

Le workflow est configuré pour les pushs vers `main` et les Pull Requests ciblant `main`.

L'exécution effective du workflow doit être vérifiée dans l'onglet **Actions** du dépôt GitHub.

## 10. Sécurité et règles métier

### Assistant de commande

- Les prix ne sont pas déterminés par le modèle IA.
- Les quantités et les stocks sont contrôlés côté backend.
- Les règles métier sont exécutées par le code Java.

### Assistant médical

- Vérification du patient et de la référence du document.
- Vérification de l'existence d'une prescription autorisée.
- Envoi uniquement lorsque les conditions sont satisfaites.
- Prévention des envois multiples.
- En cas de doute ou d'échec incertain, le traitement nécessite une vérification.

Les données médicales doivent être traitées avec une attention particulière à la confidentialité et aux autorisations d'accès.

## 11. Démonstration

Les scénarios de démonstration doivent être préparés et vérifiés avant la présentation.

### Scénario 1 : Assistant de commande

Exemple de message client :

```text
Bonjour, je voudrais un devis pour du ciment.
```

Puis :

```text
Je veux 20 sacs de ciment.
```

La démonstration doit permettre de présenter la compréhension du message et le traitement des règles métier.

### Scénario 2 : Assistant médical

Présenter le parcours de réception d'un document médical, la vérification de la prescription autorisée et la transmission du document au destinataire prévu.

Un scénario de transmission PDF a été testé avec un destinataire autorisé.

### Préparation de la démonstration

- Tester les scénarios à l'avance.
- Vérifier la connexion WhatsApp.
- Vérifier que le backend et PostgreSQL fonctionnent.
- Préparer des captures d'écran des étapes importantes.
- Conserver des captures des résultats obtenus en cas de problème de connexion WhatsApp ou Internet.

Les captures d'écran servent de support de démonstration et ne remplacent pas un test réel.

## 12. Infrastructure

Le dossier suivant contient les fichiers Terraform :

```text
piolet-whats/infra/
```

Les commandes de validation exécutées sont :

```powershell
terraform init
```

```powershell
terraform fmt -check -recursive
```

```powershell
terraform validate
```

La configuration Terraform a été validée. Aucun déploiement cloud (`terraform apply`) n'est déclaré comme réalisé.

## 13. Améliorations possibles

- Ajouter davantage de tests automatisés.
- Renforcer la supervision et la journalisation.
- Améliorer la gestion des erreurs WhatsApp.
- Étendre les scénarios de commande.
- Renforcer les contrôles de sécurité et de confidentialité.
- Préparer le déploiement sur une infrastructure cloud.

## 14. Auteur

**Akram El Masfioui**

Projet réalisé dans le cadre d'un test technique autour du développement logiciel, de l'intégration WhatsApp et des assistants intelligents.