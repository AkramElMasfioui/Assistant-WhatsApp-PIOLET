# PIOLET Test Technique

## Présentation

Ce dépôt contient deux exercices indépendants réalisés dans le cadre d'un test technique.

### Exercice 1 : Assistant de commande WhatsApp – PIOLET

Développement d'un assistant permettant aux clients de commander des matériaux de construction via WhatsApp.

### Exercice 2 : Assistant médical WhatsApp

Réception des résultats d'analyses médicales au format PDF via WhatsApp et transmission de l'ordonnance après autorisation explicite du médecin.

## Technologies

- Java 17
- Spring Boot 4.x
- Maven
- Spring AI 2.x
- Spring Data JPA
- Flyway
- H2 Database
- WhatsApp Cloud API

## Structure du projet

```text
piolet-test/
├── piolet-order/
├── medical-assistant/
├── .gitignore
├── .env.example
└── README.md
```

## Livrables

### Exercice 1 – PIOLET
- [ ] Réception des messages WhatsApp.
- [ ] Compréhension des demandes clients.
- [ ] Gestion des produits et des prix.
- [ ] Vérification des stocks.
- [ ] Gestion des quantités et des commandes.
- [ ] Réponse automatique au client.

### Exercice 2 – Assistant médical
- [ ] Réception des PDF via WhatsApp.
- [ ] Extraction des informations des analyses.
- [ ] Traitement et interprétation assistés par IA.
- [ ] Validation obligatoire par un médecin.
- [ ] Envoi de l'ordonnance autorisée.

## Commandes testées

| Commande | Objectif |
|---|---|
| `git clone` | Cloner le dépôt |
| `git status` | Vérifier l'état Git |
| `git switch` | Changer de branche |
| `git add` | Ajouter des fichiers |
| `git commit` | Enregistrer les modifications |
| `git push` | Publier les modifications |

## Étapes proposées

1. Préparation du dépôt GitHub.
2. Création de la structure Spring Boot.
3. Mise en place de la communication WhatsApp en simulation.
4. Développement de l'exercice PIOLET.
5. Développement de l'exercice médical.
6. Intégration et tests.
7. Documentation finale.

## Règles métier et sécurité

- Le LLM sert uniquement à comprendre les messages.
- Les prix, quantités et stocks sont gérés par le code Java.
- Une ordonnance ne peut être envoyée qu'après autorisation explicite du médecin.
- Aucun secret ou token ne doit être stocké dans Git.
- Les données médicales doivent être protégées et accessibles uniquement aux personnes autorisées.