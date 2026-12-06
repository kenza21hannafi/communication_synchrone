# TP Microservices — Eureka et OpenFeign

## Présentation
Ce projet met en œuvre une architecture microservices avec découverte de services via Eureka et communication synchrone avec OpenFeign.

## Architecture
- **Discovery** : serveur Eureka — port 8761
- **Gateway** : passerelle API
- **Candidat** : gestion des candidats — port 8081
- **Job** : gestion des offres d'emploi — port 8082
- **Canditature** : gestion des candidatures — port 8085

## Technologies
- Java 17
- Spring Boot
- Spring Cloud Netflix Eureka
- Spring Cloud OpenFeign
- Spring Data JPA
- PostgreSQL
- Swagger / OpenAPI

## Lancement
1. Démarrer le serveur Eureka (`discovery`).
2. Démarrer les microservices `candidat` et `job`.
3. Démarrer le microservice `canditature`.
4. Vérifier l'enregistrement des services sur http://localhost:8761.

## Documentation API
Les interfaces Swagger sont disponibles, selon la configuration de chaque service, sur :

- Candidat : http://localhost:8081/swagger-ui/index.html
- Job : http://localhost:8082/swagger-ui/index.html
- Canditature : http://localhost:8085/swagger-ui/index.html

## Tests réalisés
- Vérification de l'enregistrement des services dans Eureka
- Appels aux services Candidat et Job via OpenFeign
- Création d'une candidature
- Vérification du rejet d'une candidature en doublon
- Vérification de la gestion des identifiants inexistants