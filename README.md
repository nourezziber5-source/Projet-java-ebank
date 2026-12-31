# E-Bank

Application bancaire en architecture microservices : consultation des comptes, demandes de crédit traitées par un conseiller, notifications et assistant IA.

**Auteur : nourezziber5**

![Build](https://github.com/nourezziber5-source/Projet-java-ebank/actions/workflows/build.yml/badge.svg)

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Captures de l'application](#captures-de-lapplication)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Démarrage](#démarrage)
- [API](#api)
- [Assistant IA et bots](#assistant-ia-et-bots)
- [Sécurité](#sécurité)
- [Tests](#tests)
- [En cas de problème](#en-cas-de-problème)

## Fonctionnalités

| Profil | Ce qu'il peut faire |
|---|---|
| Client | Voir les comptes, demander un crédit, suivre ses demandes, recevoir une notification après la décision, lier son compte Telegram |
| Conseiller | Voir toutes les demandes, les accepter ou les refuser avec un motif, consulter les statistiques par période |
| Tous | Se connecter avec Keycloak, interroger l'assistant IA |

## Captures de l'application

Captures prises sur l'application lancée, avec les données de démonstration.

### Connexion

![Page de connexion](docs/screenshots/01-login.png)

### Liste des comptes

![Liste des comptes](docs/screenshots/02-accounts.png)

### Client : demande de crédit et notification

![Demande de crédit et notification](docs/screenshots/03-client-credits.png)

### Conseiller : demande en attente

![Demande en attente](docs/screenshots/04-advisor-pending.png)

### Conseiller : décision et statistiques

![Décision et statistiques](docs/screenshots/05-advisor-decision.png)

### Eureka : services enregistrés

![Services enregistrés dans Eureka](docs/screenshots/06-eureka.png)

### Swagger : API des clients

![Swagger de customer-service](docs/screenshots/07-swagger.png)

## Architecture

```mermaid
flowchart LR
    front[Angular :4200] --> gateway[gateway-service :9999]
    front --> keycloak[Keycloak :8180]
    gateway --> bot[telegram-bot-service :8070]
    gateway --> customer[customer-service :8056]
    gateway --> ebank[ebank-service :8057]
    gateway --> credit[credit-service :8068]
    gateway --> notification[notification-service :8071]
    ebank -->|OpenFeign| customer
    credit -->|credit-events| kafka[(Kafka :9092)]
    kafka --> notification
    bot -->|MCP| customer
    bot -->|MCP| ebank
    bot -->|MCP| credit
```

Les services lisent leur configuration dans `config-service` et s'enregistrent dans Eureka (`discovery-service`).

| Module | Port | Rôle |
|---|---|---|
| `config-service` | 8888 | Configuration centralisée |
| `discovery-service` | 8761 | Annuaire des services (Eureka) |
| `gateway-service` | 9999 | Point d'entrée unique et CORS |
| `customer-service` | 8056 | Clients de la banque |
| `ebank-service` | 8057 | Comptes bancaires, avec circuit breaker vers `customer-service` |
| `credit-service` | 8068 | Demandes de crédit, décisions et statistiques |
| `notification-service` | 8071 | Notifications créées à partir des événements Kafka |
| `telegram-bot-service` | 8070 | Assistant IA (web, Telegram, Discord) |
| `angular-front` | 4200 | Interface web |

## Technologies

- **Backend** : Java 21, Spring Boot 4.1, Spring Cloud (Config, Eureka, Gateway, OpenFeign, Resilience4j), Spring Data JPA, H2
- **Messagerie** : Apache Kafka
- **Sécurité** : Keycloak, OAuth 2.0, JWT
- **IA** : Spring AI, Model Context Protocol (MCP), OpenAI
- **Frontend** : Angular 21, Bootstrap 5
- **Outils** : Maven, Docker Compose, GitHub Actions, Swagger

## Démarrage

### Prérequis

- JDK 21
- Node.js 22
- Docker Desktop, démarré

```bash
git clone https://github.com/nourezziber5-source/Projet-java-ebank.git
cd Projet-java-ebank
```

### Avec IntelliJ IDEA

Ouvrir le dossier du projet, attendre l'import Maven, puis :

1. Dans le terminal : `docker compose up -d`
2. Lancer **1 - Config et Eureka** et attendre que http://localhost:8761 s'ouvre
3. Lancer **2 - Services E-Bank**
4. Lancer **3 - Front npm install** (la première fois seulement)
5. Lancer **4 - Front Angular**, puis ouvrir http://localhost:4200

### Avec le script Windows

```powershell
powershell -ExecutionPolicy Bypass -File .\start-all.ps1
cd angular-front
npm install
npm start
```

### À la main

Lancer chaque commande dans son propre terminal, dans cet ordre, en attendant que chaque service soit prêt (sous Windows : `mvnw.cmd`).

```bash
docker compose up -d
./mvnw -pl config-service spring-boot:run
./mvnw -pl discovery-service spring-boot:run
./mvnw -pl customer-service spring-boot:run
./mvnw -pl ebank-service spring-boot:run
./mvnw -pl credit-service spring-boot:run
./mvnw -pl notification-service spring-boot:run
./mvnw -pl gateway-service spring-boot:run
```

### Comptes de démonstration

Mot de passe : `1234` (usage local uniquement).

| Utilisateur | Rôle |
|---|---|
| `client1`, `client2` | Client |
| `advisor` | Conseiller |

## API

Toutes les routes passent par la gateway (http://localhost:9999) et demandent un jeton Keycloak.

| Méthode | Route | Accès |
|---|---|---|
| GET | `/CUSTOMER-SERVICE/customers` | Connecté |
| GET | `/CUSTOMER-SERVICE/customers/{id}` | Connecté |
| POST | `/CUSTOMER-SERVICE/customers` | Conseiller |
| DELETE | `/CUSTOMER-SERVICE/customers/{id}` | Conseiller |
| GET | `/EBANK-SERVICE/accounts` | Connecté |
| GET | `/EBANK-SERVICE/accounts/{id}` | Connecté |
| POST | `/CREDIT-SERVICE/credits` | Client |
| GET | `/CREDIT-SERVICE/credits/mine` | Client |
| POST | `/CREDIT-SERVICE/credits/telegram-code` | Client |
| GET | `/CREDIT-SERVICE/credits/{reference}` | Client concerné ou conseiller |
| GET | `/CREDIT-SERVICE/credits` | Conseiller |
| PUT | `/CREDIT-SERVICE/credits/{reference}/decision` | Conseiller |
| GET | `/CREDIT-SERVICE/credits/stats?from=2026-12-01&to=2026-12-31` | Conseiller |
| GET | `/NOTIFICATION-SERVICE/notifications` | Client |
| GET | `/TELEGRAM-BOT-SERVICE/chat?question=...` | Connecté |

Obtenir un jeton :

```bash
curl -X POST http://localhost:8180/realms/ebank/protocol/openid-connect/token \
  -d grant_type=password -d client_id=ebank-angular \
  -d username=client1 -d password=1234
```

Envoyer ensuite la valeur de `access_token` dans l'en-tête `Authorization: Bearer <jeton>`.

Exemples de corps de requête :

```json
{ "amount": 50000, "months": 24 }
```

```json
{ "accepted": true, "reason": "Revenus stables" }
```

Collection Postman : importer `postman/e-bank.postman_collection.json`, puis lancer les dossiers dans l'ordre. Les requêtes « Login » enregistrent le jeton automatiquement.

Swagger : http://localhost:8056/swagger-ui.html (clients) et http://localhost:8057/swagger-ui.html (comptes).

## Assistant IA et bots

`telegram-bot-service` est optionnel. Sans clé OpenAI, le reste de l'application fonctionne, mais l'assistant ne répond pas. Ces variables se définissent dans les variables d'environnement de Windows (redémarrer ensuite IntelliJ) ou dans le terminal :

| Variable | Rôle |
|---|---|
| `OPENAI_API_KEY` | Clé OpenAI, nécessaire pour l'assistant |
| `TELEGRAM_BOT_TOKEN` | Active le bot Telegram |
| `AI_ALLOWED_CHAT_IDS` | Conversations Telegram autorisées à interroger l'IA (envoyer `/id` au bot pour connaître la sienne) |
| `DISCORD_BOT_TOKEN` | Active le bot Discord (« Message Content Intent » à activer) |
| `DISCORD_ALLOWED_USER_IDS` | Utilisateurs Discord autorisés |

Ne jamais écrire une vraie clé dans les fichiers du dépôt, y compris dans `.run`.

Demander un crédit depuis Telegram :

1. Dans l'application, page **My credits**, cliquer sur **Get a Telegram link code**
2. Envoyer `/link CODE` au bot (code valable 5 minutes)
3. Envoyer `/credit`, puis le montant, la durée en mois et `YES`
4. Suivre la demande avec `/status`

## Sécurité

- Chaque service métier vérifie lui-même le jeton Keycloak et les rôles.
- L'assistant demande un jeton et garde une conversation séparée par utilisateur.
- Un client ne voit que ses propres demandes et notifications.
- Seul un conseiller peut ajouter ou supprimer un client de la banque.
- Les outils MCP sont réservés au compte technique du bot.
- Si `customer-service` est arrêté, les comptes restent consultables et le client s'affiche « Not available ».

## Tests

```bash
./mvnw verify
cd angular-front
npm install
npm test -- --watch=false
```

GitHub Actions compile et teste le backend et le frontend à chaque envoi.

## En cas de problème

| Symptôme | Solution |
|---|---|
| « Invalid username or password » avec un compte de démonstration | Recréer Keycloak : `docker compose up -d --force-recreate keycloak`, puis supprimer les dossiers `data` des services, car les identifiants changent |
| Erreur 503 juste après le démarrage | Attendre environ 30 secondes, le temps que les services s'enregistrent dans Eureka |
| « Port already in use » | Arrêter l'autre programme qui utilise ce port |
| Un service démarre sur le port 8080 | `config-service` n'était pas prêt : le lancer d'abord, puis relancer le service |
| Erreurs Lombok dans IntelliJ | Activer « Enable annotation processing » |
