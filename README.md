# Actualites Polytechniciennes

Projet d architecture logicielle refait en Java avec Spring Boot et Thymeleaf.

Le projet reprend l esprit visuel de l ancien projet PHP : header noir, navigation sticky noire, cartes d articles grises, typographie Arial, pages sobres en noir, blanc et gris.

## Technologies

- Java 17
- Spring Boot 3
- Spring MVC
- Spring Security
- Spring Data JPA
- Thymeleaf
- Spring Web Services pour SOAP
- Spring Web pour REST
- Flyway
- H2 par defaut, adaptable vers MySQL ou PostgreSQL
- Maven

## Lancer le site

```bash
cd news-spring
mvn spring-boot:run
```

Application web :

```text
http://localhost:8080
```

Base H2 par defaut :

```text
jdbc:h2:file:./data/actualites
```

Pour utiliser MySQL ou PostgreSQL, modifier les variables :

```bash
export DB_URL=jdbc:mysql://localhost:3306/actualites
export DB_USERNAME=root
export DB_PASSWORD=secret
export DB_DRIVER=com.mysql.cj.jdbc.Driver
```

## Comptes de test

```text
admin / admin123
editor / editor123
```

Le jeton SOAP de test est :

```text
token-demo-soap-123456
```

## Routes web

- `/` : derniers articles avec pagination
- `/categories/{id}/articles` : articles par categorie
- `/articles/{id}` : detail article
- `/login` : connexion
- `/editor/articles` : CRUD articles
- `/editor/categories` : CRUD categories
- `/admin/users` : CRUD utilisateurs
- `/admin/tokens` : gestion des jetons SOAP

## REST

Le format peut etre choisi avec `format=json`, `format=xml` ou avec l entete `Accept`.

```text
GET /api/articles?format=json
GET /api/articles?format=xml
GET /api/categories/articles?format=json
GET /api/categories/articles?format=xml
GET /api/categories/{id}/articles?format=json
GET /api/categories/{id}/articles?format=xml
```

Exemples :

```bash
curl http://localhost:8080/api/articles?format=json
curl http://localhost:8080/api/articles?format=xml
```

## SOAP

Endpoint SOAP :

```text
POST http://localhost:8080/ws
WSDL: http://localhost:8080/ws/users.wsdl
Namespace: http://polytech.sn/actualites/soap
```

Operations disponibles :

- `authenticateRequest`
- `listUsersRequest`
- `addUserRequest`
- `updateUserRequest`
- `deleteUserRequest`

Exemple d authentification :

```bash
curl -H "Content-Type: text/xml" -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:act="http://polytech.sn/actualites/soap"><soapenv:Header/><soapenv:Body><act:authenticateRequest><act:username>admin</act:username><act:password>admin123</act:password></act:authenticateRequest></soapenv:Body></soapenv:Envelope>' http://localhost:8080/ws
```

Exemple de liste des utilisateurs :

```bash
curl -H "Content-Type: text/xml" -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:act="http://polytech.sn/actualites/soap"><soapenv:Header/><soapenv:Body><act:listUsersRequest><act:token>token-demo-soap-123456</act:token></act:listUsersRequest></soapenv:Body></soapenv:Envelope>' http://localhost:8080/ws
```

## Client Java SOAP

L application cliente est dans le module `user-client`.

```bash
cd news-spring/user-client
mvn exec:java
```

Au lancement, le client demande :

1. login
2. mot de passe
3. jeton SOAP si le compte est administrateur

Toutes les operations de gestion des utilisateurs passent ensuite par SOAP.

## Architecture

Le code est organise par responsabilite :

- `domain/entity` : entites JPA
- `repository` : acces aux donnees
- `service` : logique metier
- `web/controller` : pages Thymeleaf
- `rest/controller` : API REST
- `soap/endpoint` : services SOAP
- `security` : configuration Spring Security
- `dto` : objets exposes par REST et formulaires simples
- `config` : configuration MVC et SOAP
- `exception` : exceptions metier simples

Les migrations Flyway se trouvent dans `src/main/resources/db/migration`.

## Verification

```bash
mvn test
cd user-client
mvn test
```
