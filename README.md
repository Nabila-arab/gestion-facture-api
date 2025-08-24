# Gestion Facture API

## Présentation

Ce projet est une API de gestion de factures et de clients, développée en Java avec le framework Spring Boot. Il permet la création, la modification, la recherche et la gestion des factures et des clients pour une application CRM.

## Technologies utilisées

- **Java 17**
- **Spring Boot** (REST, Data JPA, Test)
- **Hibernate** (ORM)
- **H2** (base de données en mémoire pour les tests)
- **Maven** (gestion des dépendances)
- **Lombok** (réduction du code boilerplate)
- **PlantUML & Mermaid** (documentation et diagrammes)

## Architecture hexagonale (Ports & Adapters)

L'application suit le modèle d'architecture hexagonale (aussi appelée "Ports & Adapters") :

- **Domaine** : contient la logique métier (entités, services, règles métier).
- **Application** : orchestre les cas d'utilisation métier, fait le lien entre le domaine et les ports.
- **Exposition** : expose l'API REST (contrôleurs), reçoit les requêtes HTTP et les transmet à l'application.
- **Infrastructure** : gère la persistance (repositories JPA, accès base de données) et les intégrations externes.

Ce découpage permet de séparer la logique métier des détails techniques et facilite les tests, la maintenance et l'évolution du projet.

## Structure du projet

- `domain/` : entités, services métier
- `application/` : cas d'utilisation, services applicatifs
- `exposition/` : contrôleurs REST
- `infrastructure/` : repositories, configuration technique
- `doc/` : documentation, diagrammes Mermaid et PlantUML
- `test/` : tests unitaires et d'intégration

## Fonctionnalités principales

- Gestion des clients (CRUD)
- Gestion des factures (CRUD, recherche, mise à jour)
- Documentation technique (diagrammes, README)
- Tests unitaires pour chaque couche

## Démarrage

1. Cloner le projet
2. Lancer `mvnw spring-boot:run` pour démarrer l'API
3. Accéder à l'API via Postman ou un navigateur sur `http://localhost:8080`

## Bonnes pratiques

- Respect de l'architecture hexagonale
- Séparation claire des responsabilités
- Tests unitaires pour chaque couche
- Documentation à jour (diagrammes, explications)

## Pour aller plus loin

- Ajouter des tests d'intégration
- Sécuriser l'API (Spring Security)
- Connecter à une base de données réelle (PostgreSQL, MySQL)
- Déployer sur le cloud

---

Pour toute question ou contribution, consultez la documentation dans le dossier `doc/` ou contactez l'équipe projet.

