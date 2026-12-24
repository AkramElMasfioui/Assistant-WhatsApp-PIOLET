# Assistant WhatsApp PIOLET

## Présentation

Application intelligente permettant aux clients de commander des matériaux de construction via WhatsApp.

Le projet utilise Spring Boot et Spring AI pour comprendre les demandes en langage naturel, gérer les devis et les commandes, et traiter les messages vocaux.

## Fonctionnalités implémentées

- Réception et traitement des messages WhatsApp via WhatsApp Cloud API.
- Gestion des messages entrants et prévention des doublons.
- Catalogue des produits avec prix et stocks.
- Calcul des devis selon la surface ou le nombre de pièces.
- Création, modification, annulation et validation des devis.
- Confirmation des commandes et réservation transactionnelle du stock.
- Compréhension des messages en français avec Google Gemini et Spring AI.
- Consultation du catalogue par l'IA via un outil en lecture seule.
- Gestion des demandes ambiguës avec une question de clarification.
- Téléchargement et transcription des messages vocaux WhatsApp.
- Suppression des fichiers audio temporaires.

## Technologies

- Java 17
- Spring Boot 4.x
- Maven
- Spring AI 2.x
- Google Gemini
- Spring Data JPA
- PostgreSQL
- Flyway
- WhatsApp Cloud API
- REST API
- JUnit

## Architecture

Le projet est organisé en deux niveaux :

- `pom.xml` : configuration Maven parent.
- `piolet-whats/` : application Spring Boot.

Les principaux packages de l'application :

- `ai` : compréhension des messages et intégration Spring AI.
- `config` : configuration de l'application et sécurité.
- `order` : gestion des devis et commandes.
- `whatsapp` : webhook, communication WhatsApp et traitement des messages.
- `admin` : fonctionnalités d'administration.
- `prescription` : espace prévu pour l'exercice médical.

## Prérequis

- JDK 17 ou supérieur.
- Maven (ou le wrapper Maven fourni).
- PostgreSQL.
- Un compte Meta Developer avec WhatsApp Cloud API.
- Une clé API Google Gemini.

## Configuration

1. Créer une base de données PostgreSQL nommée `piolet_db`.
2. Configurer les propriétés de connexion à PostgreSQL.
3. Renseigner les paramètres WhatsApp Cloud API.
4. Configurer la clé API Google Gemini.
5. Configurer le token de vérification du webhook.

Les paramètres sensibles doivent rester dans la configuration locale et ne jamais être publiés sur GitHub.

Ne jamais publier `application.properties`, les tokens WhatsApp ou les clés API.

## Compilation et tests

Depuis le dossier `piolet-whats` :

```powershell
.\mvnw.cmd clean test
```

## Démarrage

Depuis le dossier `piolet-whats` :

```powershell
.\mvnw.cmd spring-boot:run
```

L'application démarre par défaut sur le port `8080`.

## API principales

| Endpoint | Méthode | Description |
|---|---|---|
| `/webhook/whatsapp` | GET/POST | Vérification et réception des webhooks WhatsApp |
| `/api/products` | GET | Consultation du catalogue |
| `/api/quotes` | POST | Création d'un devis |
| `/api/orders/confirm` | POST | Confirmation d'un devis |
| `/api/ai/understand` | POST | Test de compréhension des messages |
| `/actuator/health` | GET | État de santé de l'application |

## Règles métier et sécurité

- Le LLM interprète les demandes, mais ne calcule jamais les prix.
- Les prix, quantités et stocks sont contrôlés par Java.
- La réservation du stock est transactionnelle.
- La validation d'un devis exige une phrase de confirmation stricte.
- Les messages WhatsApp en double ne doivent pas créer plusieurs commandes.
- Les secrets et clés API ne doivent jamais être versionnés.
- Les données médicales de l'exercice 2 nécessiteront des contrôles d'accès et une validation médicale explicite.

## Exercice 2 : Assistant médical WhatsApp

Cette partie prévoit la réception de résultats médicaux au format PDF et la transmission d'une ordonnance uniquement après autorisation explicite d'un médecin. Elle reste à développer.

## État du projet

L'exercice 1 (assistant de commande PIOLET) est implémenté et testé sur les scénarios principaux, notamment les messages texte, les messages vocaux, les devis et les commandes.