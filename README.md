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
    I --> K[(PostgreSQL)]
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
| Tests | JUnit, Maven |
| Conteneurisation | Docker |
| Infrastructure | Terraform, Google Cloud |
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
│   │   └── main.tf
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
| Transmission d'un PDF médical autorisé | Testée |

### Vérification de santé

Endpoint :

```text
http://localhost:8080/actuator/health
```

Commande PowerShell :

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health | ConvertTo-Json -Depth 5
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

### État des fonctionnalités

Le webhook WhatsApp et le scénario médical de transmission d'un PDF autorisé ont été testés.

Les scénarios complets de commande et certaines intégrations restent à finaliser et à valider.

## 9. Intégration continue – GitHub Actions

Le workflow est défini dans :

```text
.github/workflows/ci.yml
```

Il automatise trois étapes principales.

### 1. Maven tests

- Configure Java 17.
- Utilise le cache Maven.
- Exécute `./mvnw verify` dans `piolet-whats`.
- Arrête le job si les vérifications Maven échouent.

### 2. Terraform validation

- Installe Terraform.
- Vérifie le formatage avec `terraform fmt -check -recursive`.
- Initialise Terraform avec `terraform init -backend=false`.
- Vérifie la configuration avec `terraform validate`.
- Arrête le job si une vérification échoue.

### 3. Docker build

- Attend la réussite des jobs Maven et Terraform grâce à `needs`.
- Construit l'image Docker à partir de `piolet-whats/Dockerfile`.
- Ne s'exécute pas si l'un des deux jobs précédents échoue.

### Déclencheurs

Le workflow est configuré pour :

- Les pushs sur la branche `main`.
- Les Pull Requests ciblant la branche `main`.

### Schéma du pipeline

```text
Push / Pull Request vers main
              |
       +------+------+
       |             |
   Maven tests   Terraform validation
       |             |
       +------+------+
              |
         Docker build
```

Le pipeline automatise les tests, la validation Terraform et la construction Docker. Il ne réalise pas de déploiement automatique sur Google Cloud.

**État :** workflow configuré dans le dépôt ; son exécution effective sur GitHub Actions reste à vérifier dans l'onglet Actions.

## 10. Infrastructure Google Cloud – Terraform

Le dossier suivant contient les fichiers Terraform :

```text
piolet-whats/infra/
```

Fichier principal :

```text
piolet-whats/infra/main.tf
```

L'objectif est de représenter une infrastructure Google Cloud destinée à héberger l'application PIOLET.

### Ressources représentées

| Ressource | Rôle |
|---|---|
| Cloud Run v2 | Héberger l'application Spring Boot |
| Service Account | Identité d'exécution de Cloud Run |
| Artifact Registry | Stocker les images Docker |
| Cloud SQL | Héberger PostgreSQL en production |
| Secret Manager | Stocker les tokens et clés API |
| Cloud Storage | Stocker les documents PDF |
| IAM | Gérer les autorisations entre services |

### Liaison entre Cloud Run et son identité

Le compte de service est associé directement au service Cloud Run :

```hcl
resource "google_service_account" "cloud_run_sa" {
  account_id   = "piolet-cloud-run"
  display_name = "PIOLET Cloud Run execution account"
}

resource "google_cloud_run_v2_service" "piolet" {
  name     = "piolet-whats"
  location = var.region
  project  = var.project_id

  template {
    service_account = google_service_account.cloud_run_sa.email

    containers {
      image = var.image
    }
  }

  depends_on = [
    google_service_account.cloud_run_sa
  ]
}
```

### Paramètres configurables

- `project_id` : identifiant du projet Google Cloud.
- `region` : région de déploiement.
- `image` : URI de l'image Docker stockée dans Artifact Registry.

### Rôle des autres ressources proposées

**Artifact Registry :**
- Stocker les images Docker.
- Permettre à Cloud Run de récupérer l'image de l'application.

**Cloud SQL :**
- Héberger la base PostgreSQL en production.
- Fournir une connexion sécurisée à Cloud Run.

**Secret Manager :**
- Stocker les secrets WhatsApp.
- Stocker la clé API Gemini.
- Stocker les informations sensibles de connexion à la base de données.

**Cloud Storage :**
- Stocker les documents PDF.
- Éviter de dépendre du stockage local du conteneur.

**IAM :**
- Attribuer uniquement les permissions nécessaires à chaque service.
- Contrôler les accès aux images, secrets, bases de données et documents.

Ces ressources complémentaires et leurs dépendances sont décrites dans les commentaires de `main.tf`. Elles ne sont pas toutes créées automatiquement par la configuration actuelle.

### Commandes Terraform exécutées

Initialisation :

```powershell
terraform init
```

Vérification du formatage :

```powershell
terraform fmt -check -recursive
```

Validation :

```powershell
terraform validate
```

**Résultat :** les commandes d'initialisation, de formatage et de validation ont été exécutées avec succès.

**Important :** aucun déploiement réel sur Google Cloud (`terraform apply`) n'a été effectué. Cette configuration constitue une proposition d'infrastructure.

## 11. Sécurité et règles métier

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

## 12. Démonstration

Les scénarios suivants permettent de présenter les objectifs du projet.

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

**État :** scénario complet à finaliser et à valider.

### Scénario 2 : Assistant médical

Présenter le parcours de réception d'un document médical, la vérification de la prescription autorisée et la transmission du document au destinataire prévu.

**État :** un scénario de transmission PDF a été testé avec un destinataire autorisé.

### Préparation de la démonstration

- Tester les scénarios à l'avance.
- Vérifier la connexion WhatsApp.
- Vérifier que le backend et PostgreSQL fonctionnent.
- Préparer des captures d'écran des étapes importantes.
- Conserver des captures des résultats obtenus en cas de problème de connexion WhatsApp ou Internet.

Les captures d'écran servent de support de démonstration et ne remplacent pas un test réel.

## 13. Améliorations possibles

- Ajouter davantage de tests automatisés.
- Renforcer la supervision et la journalisation.
- Améliorer la gestion des erreurs WhatsApp.
- Étendre les scénarios de commande.
- Renforcer les contrôles de sécurité et de confidentialité.
- Préparer le déploiement sur une infrastructure cloud.

## 14. Auteur

**Akram El Masfioui**

