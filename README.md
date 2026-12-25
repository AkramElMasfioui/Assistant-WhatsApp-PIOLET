# PIOLET – WhatsApp Assistant & Agentic AI

## Présentation

PIOLET est un projet de test technique visant à développer un assistant intelligent connecté à WhatsApp, capable de traiter des demandes utilisateurs et d'automatiser certains processus métier de manière sécurisée.

Le projet couvre deux cas d'utilisation :

- **Assistant de commande :** comprendre les demandes de commande de matériaux de construction et gérer les informations commerciales.
- **Assistant médical :** recevoir des documents médicaux au format PDF et transmettre les documents autorisés au médecin concerné, selon les règles de sécurité définies.

## Architecture

```mermaid
flowchart TD
    A[Utilisateur WhatsApp] --> B[WhatsApp Cloud API]
    B --> C[Spring Boot Webhook]
    C --> D[Message Processor]
    D --> E[Assistant IA]
    D --> F[Module Commandes]
    D --> G[Module Médical]
    E --> H[Gemini API]
    F --> I[(PostgreSQL)]
    G --> I
    D --> J[Réponse WhatsApp]
```

## Technologies utilisées

| Domaine | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| IA | Spring AI, Gemini API |
| Messagerie | WhatsApp Cloud API |
| Base de données | PostgreSQL, Spring Data JPA |
| Migrations | Flyway |
| Tests | JUnit, Maven |
| Conteneurisation | Docker |
| Infrastructure | Terraform |
| CI/CD | GitHub Actions |

## Fonctionnalités

### 1. Assistant de commande

- Réception des messages WhatsApp.
- Compréhension des demandes utilisateurs avec l'IA.
- Identification des produits et des quantités demandées.
- Gestion des informations commerciales côté Java.
- Contrôle des règles métier, des prix et des stocks.

**Règle importante :** l'IA sert à comprendre les messages. Les calculs de prix, les quantités et les contrôles de stock sont gérés par le backend Java.

### 2. Assistant médical

- Réception des documents PDF via WhatsApp.
- Identification du patient et du document concerné.
- Vérification des autorisations.
- Contrôle de l'existence d'une prescription autorisée.
- Transmission du document au destinataire autorisé.
- Prévention des envois multiples.
- Gestion des cas nécessitant une vérification manuelle.

### 3. Webhooks WhatsApp

- Vérification du webhook.
- Réception des événements WhatsApp.
- Vérification de la signature des requêtes.
- Traitement asynchrone des messages.
- Gestion des messages dupliqués.

## Structure du projet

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
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/piolet/piolet_whats/
│   │   │   │   ├── admin/
│   │   │   │   ├── ai/
│   │   │   │   ├── config/
│   │   │   │   ├── medical/
│   │   │   │   │   └── prescription/
│   │   │   │   ├── order/
│   │   │   │   └── whatsapp/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── templates/
│   │   └── test/
│   ├── infra/
│   ├── Dockerfile
│   └── pom.xml
│
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## Prérequis

- JDK 17
- Maven (ou Maven Wrapper fourni)
- PostgreSQL
- Docker (facultatif)
- Un compte Meta Developer avec WhatsApp Cloud API
- Une clé API Gemini

## Configuration

Configurer les variables d'environnement nécessaires avant de démarrer l'application.

Exemple des variables à configurer :

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/piolet_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

GEMINI_API_KEY=your_gemini_api_key

WHATSAPP_ACCESS_TOKEN=your_whatsapp_access_token
WHATSAPP_PHONE_NUMBER_ID=your_phone_number_id
WHATSAPP_VERIFY_TOKEN=your_verify_token
WHATSAPP_APP_SECRET=your_app_secret
```

Ne jamais publier les clés API, tokens ou mots de passe dans GitHub.

## Lancement du projet

Depuis le dossier `piolet-whats` :

```powershell
.\mvnw.cmd clean test
```

Pour vérifier le projet :

```powershell
.\mvnw.cmd verify
```

Pour démarrer l'application après configuration :

```powershell
.\mvnw.cmd spring-boot:run
```

## Vérification de l'application

Endpoint de santé :

```http
GET http://localhost:8080/actuator/health
```

La réponse attendue lorsque l'application fonctionne correctement contient :

```json
{
  "status": "UP"
}
```

## Tests et validations réalisés

| Élément | Résultat |
|---|---|
| Maven clean test | BUILD SUCCESS |
| Maven verify | BUILD SUCCESS |
| Construction Docker | Réussie |
| Démarrage du conteneur | Vérifié |
| PostgreSQL | UP |
| Actuator Health | UP |
| Terraform init | Réussi |
| Terraform fmt | Réussi |
| Terraform validate | Réussi |
| Scénario médical PDF autorisé | Testé |
| GitHub Actions | Workflow configuré, exécution à vérifier |

**Note :** Terraform a été initialisé et validé, mais aucun déploiement cloud (`terraform apply`) n'a été effectué.

## CI/CD – GitHub Actions

Un workflow GitHub Actions est configuré pour :

- Exécuter les vérifications Maven.
- Valider la configuration Terraform.
- Construire l'image Docker.

Il est déclenché lors des pushs sur `main` et des Pull Requests ciblant `main`.

## Sécurité et règles métier

- Les secrets sont configurés via des variables d'environnement.
- Les requêtes webhook sont vérifiées.
- Les messages sont traités de manière asynchrone.
- Les messages dupliqués sont contrôlés.
- Les documents médicaux sont transmis uniquement après vérification des autorisations.
- Les opérations sensibles ne doivent pas être répétées automatiquement en cas de résultat d'envoi incertain.

## Améliorations possibles

- Renforcer les tests automatisés des scénarios métier.
- Compléter les tests d'intégration WhatsApp.
- Améliorer le monitoring et la journalisation.
- Finaliser et tester tous les scénarios de l'assistant de commande.
- Préparer un déploiement cloud.

## Auteur

**Akram El Masfioui**

Projet réalisé dans le cadre d'un test technique pour le poste de Software Engineer & Agentic AI Engineer.
