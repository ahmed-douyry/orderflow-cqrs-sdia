# OrderFlow · Examen blanc SDIA

Application de gestion de clients, produits et commandes. Les trois domaines sont chacun déployés en **deux applications indépendantes**, Command et Query. Les commandes et les événements passent par Axon Server ; les lectures utilisent des projections MySQL. Une outbox alimente Kafka et un service Kafka Streams calcule le nombre et le montant des commandes créées par fenêtre de **5 secondes**. Le frontend React utilise Keycloak avec Authorization Code et PKCE.

**Auteur : Ahmed Douyry · Master SDIA · ENSET Mohammedia · 2026–2027**

## Aperçu de l’application

### Tableau de bord et activité en direct

Les commandes persistées, leurs statuts et les statistiques Kafka Streams par fenêtre de cinq secondes.

![Tableau de bord OrderFlow avec commandes et statistiques Kafka Streams](docs/images/dashboard-desktop.png)

### Détail d’une commande

Les articles, les quantités, les remises, le total et la prochaine étape de livraison.

![Détail d’une commande avec deux articles et les actions de livraison](docs/images/order-detail.png)

### Formulaire sur mobile

La création d’une commande sur un écran de 390 pixels de large.

<p align="center">
  <img src="docs/images/mobile-form.png" alt="Formulaire de création de commande sur mobile" width="360">
</p>

## Progression illustrée par commit

Les **14 étapes de l’historique** disposent chacune d’une capture de fonctionnalité et d’une capture du test correspondant : [consulter la progression illustrée](docs/progression/README.md).

Les preuves ont été collectées sur la version finale ; les fiches indiquent les résultats réels et distinguent ces vérifications des dates rééchelonnées des commits.

## Démarrage avec Docker

Prérequis : JDK 21, Docker Compose v2, Node 22 pour le développement. Le wrapper fournit Maven. Pour les 15 conteneurs applicatifs, prévoir idéalement 4 à 6 Go de RAM disponibles pour Docker. Les JVM sont limitées pour la démonstration ; une initialisation ponctuelle prépare les droits du volume Kafka avant le démarrage du broker.

```bash
./mvnw clean verify
docker compose --profile app up -d --build
python3 scripts/wait-ready.py
```

Le premier démarrage télécharge les images et initialise les bases. Vérifier l'état :

```bash
docker compose --profile app ps
docker compose logs -f gateway-service
curl http://localhost:8888/actuator/health
```

Sur une machine disposant de peu de mémoire, remplacer le démarrage simultané par `bash scripts/start-docker.sh`. Ce script lance les services progressivement et attend leur état de santé. L'option `--no-build` réutilise les images déjà construites. Le profil fourni limite les heaps Java et allonge les délais de heartbeat Axon pour les démarrages sur une machine chargée.

Kafka dispose d'un heap de 256 Mo et d'un tampon de déduplication du log cleaner de 32 Mo, adaptés à cette démonstration locale. Les résultats vérifiés sont consignés dans [docs/validation.md](docs/validation.md).

| Interface | Adresse |
|---|---|
| Application React | http://localhost:3000 |
| Gateway | http://localhost:8888 |
| Keycloak | http://localhost:8180 |
| Eureka | http://localhost:8761 |
| Config Server | http://localhost:9999/customer-query-service/default |
| Console Axon Server | http://localhost:8024 |

Comptes de démonstration du realm `orderflow` :

| Compte | Mot de passe local | Droits |
|---|---|---|
| `admin` | `Admin123!` | Lecture et écriture |
| `viewer` | `Viewer123!` | Lecture uniquement |

La console d'administration Keycloak utilise `admin` / `admin-dev`. Ces valeurs sont réservées à l'environnement local d'examen. Les variables d'infrastructure peuvent être personnalisées à partir de `.env.example`. Les ports d'infrastructure sont publiés sur `127.0.0.1`. Les API métier ne sont pas publiées par Compose : elles passent par la Gateway.

Créer les données d'exemple puis exécuter les vérifications réelles :

```bash
python3 scripts/seed-demo.py
python3 scripts/smoke.py
```

Le jeu de démonstration est enregistré via les API réelles, sans données simulées dans React. Le script de test ajoute un client, une catégorie, un produit et une commande distincts à chaque exécution. Il contrôle les rôles HTTP, les projections, les règles métier, le cycle de livraison, le calcul monétaire et les statistiques Kafka.

```bash
docker compose --profile app stop
docker compose --profile app start
```

Les volumes conservent MySQL, les événements Axon, Kafka, Keycloak et l'état Kafka Streams. `docker compose down` conserve également les volumes. Ne supprimer les volumes que pour une réinitialisation volontaire des données.

Axon utilise une identité de nœud stable (`AXONSERVER_NODE_NAME`, par défaut `axonserver`). Conserver ce nom lorsqu'un volume Axon déjà initialisé est réutilisé : la configuration persistante du serveur le référence après une recréation de conteneur.

## Ouvrir dans IntelliJ IDEA

1. Ouvrir le **`pom.xml` à la racine** comme projet Maven.
2. Sélectionner le JDK 21 et attendre l'import Maven.
3. Démarrer uniquement l'infrastructure : `docker compose up -d`.
4. Exécuter `DiscoveryServiceApplication`, puis `ConfigServiceApplication`, puis les applications des six modules métier, `AnalyticsServiceApplication` et `GatewayServiceApplication`.
5. Dans `frontend` : `npm ci` puis `npm run dev`. Ouvrir http://localhost:5173.

Une alternative aux dix configurations IntelliJ est `bash scripts/start-local.sh` après `./mvnw package`. Les journaux et PID se trouvent dans `work/`. Utiliser `bash scripts/stop-local.sh` pour arrêter uniquement les processus lancés par ce script. Ne pas lancer les applications dans IntelliJ et les mêmes services Docker simultanément : leurs ports et identités seraient dupliqués.

Chaque module Java conserve la structure Maven standard :

```text
module/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/ma/enset/orderflow/...
    │   └── resources/application.properties
    └── test/java/ma/enset/orderflow/...
```

## Modules et architecture

```mermaid
flowchart TD
  Browser[React :3000] -->|Bearer JWT| Gateway[Spring Cloud Gateway :8888]
  Browser <-->|OIDC Code + PKCE| Keycloak[Keycloak :8180]
  Gateway --> CC[Customer Command]
  Gateway --> CQ[Customer Query]
  Gateway --> IC[Inventory Command]
  Gateway --> IQ[Inventory Query]
  Gateway --> OC[Order Command]
  Gateway --> OQ[Order Query]
  CC & IC & OC <-->|Command bus / Event store| Axon[Axon Server]
  Axon -->|Événements| CQ & IQ & OQ
  CQ --> CDB[(customer_query)]
  IQ --> IDB[(inventory_query)]
  OQ --> ODB[(order_query + outbox)]
  ODB --> Publisher[Outbox publisher]
  Publisher --> Kafka[Kafka orders.created]
  Kafka --> Streams[Kafka Streams / fenêtres 5 s]
  Gateway --> Streams
  OC & IC <-->|Query bus : références catalogue/client| Axon
  Discovery[Eureka] -. découverte .-> Gateway
  Config[Config Server] -. configuration .-> Gateway
```

| Module | Port local IntelliJ | Fonction |
|---|---:|---|
| `common-api` | — | Contrats immuables : commandes, événements, queries et DTO |
| `common-security` | — | Validation des JWT, rôles, CORS et erreurs HTTP |
| `customer-command-service` | 8081 | Création et modification des clients |
| `customer-query-service` | 8082 | Projections et requêtes clients |
| `inventory-command-service` | 8083 | Catégories, produits, variation de stock et état |
| `inventory-query-service` | 8084 | Projections et requêtes du catalogue |
| `order-command-service` | 8085 | Commandes multi-lignes et cycle de vie |
| `order-query-service` | 8086 | Projection des commandes et outbox transactionnelle |
| `analytics-service` | 8087 | Kafka Streams et lecture des fenêtres |
| `discovery-service` | 8761 | Registre Eureka |
| `config-service` | 9999 | Configuration centralisée avec backend natif |
| `gateway-service` | 8888 | Routage `lb://` et contrôle des JWT |

Les trois schémas MySQL partagent un serveur pour économiser les ressources, tout en gardant la propriété des données séparée. En production, chaque service peut disposer d'une instance et d'un utilisateur SQL distincts.

## Modèle métier

```mermaid
classDiagram
  class Customer {
    UUID id
    String name
    String address
    String email
    String phone
  }
  class Category {
    UUID id
    String name
    String description
  }
  class Product {
    UUID id
    String name
    BigDecimal price
    int stock
    ProductState state
  }
  class PurchaseOrder {
    UUID id
    Instant createdAt
    LocalDate deliveryDate
    String deliveryAddress
    OrderStatus status
    BigDecimal total
  }
  class OrderLine {
    UUID id
    UUID productId
    int quantity
    BigDecimal unitPrice
    BigDecimal discount
  }
  Customer "1" --> "0..*" PurchaseOrder : passe
  Category "1" --> "0..*" Product : classe
  PurchaseOrder "1" *-- "1..*" OrderLine : contient
  Product "1" <-- "0..*" OrderLine : référence
```

Les associations entre domaines sont des identifiants et des instantanés, sans jointure JPA entre les bases des services. Le nom du client, le nom du produit et le prix unitaire sont figés lors de la création d'une commande.

États produit : `AVAILABLE`, `OUT_OF_STOCK`, `PRODUCTION`, `DISCONTINUED`.

Cycle commande : `CREATED → ACTIVATED → PREPARING → SHIPPED → DELIVERED`. L'abandon est possible avant expédition et devient définitif. Une commande livrée ne peut plus changer de statut.

Les remises sont des fractions entre `0` et `1`. Le total est calculé avec `BigDecimal` : somme des lignes `prix × quantité × (1 − remise)`, arrondies chacune à deux décimales avec `HALF_UP`.

## API

Toutes les routes suivantes passent par la Gateway. Les GET nécessitent `USER` ou `ADMIN` ; toutes les écritures nécessitent `ADMIN`.

| Méthode | Route | Corps / résultat |
|---|---|---|
| POST | `/api/commands/customers` | `name,address,email,phone` → `202 {id}` |
| PUT | `/api/commands/customers/{id}` | mêmes champs |
| POST | `/api/commands/categories` | `name,description` |
| POST | `/api/commands/products` | `name,categoryId,price,stock,state` |
| PATCH | `/api/commands/products/{id}/stock` | `{ "delta": 5 }` |
| PATCH | `/api/commands/products/{id}/state` | `{ "state": "PRODUCTION" }` |
| POST | `/api/commands/orders` | voir exemple ci-dessous |
| PATCH | `/api/commands/orders/{id}/status` | `{ "status": "ACTIVATED" }` |
| GET | `/api/queries/customers[/{id}]` | liste ou détail |
| GET | `/api/queries/categories[/{id}]` | liste ou détail |
| GET | `/api/queries/products[/{id}]` | liste ou détail |
| GET | `/api/queries/orders[/{id}]` | liste ou détail avec lignes et total |
| GET | `/api/analytics/windows` | jusqu'à 60 fenêtres récentes, non vides |

```json
{
  "customerId": "UUID_CLIENT",
  "deliveryDate": "2026-12-02",
  "deliveryAddress": "Mohammedia",
  "lines": [{"productId": "UUID_PRODUIT", "quantity": 2, "discount": 0.10}]
}
```

Le prix est relu côté serveur dans le catalogue par le Query Bus Axon ; le navigateur ne peut pas imposer un prix. Une réponse `202` confirme l'enregistrement de la commande, pas la disponibilité immédiate de sa projection. Les scripts et React attendent cette cohérence éventuelle.

Sur le bus Axon, les réponses de liste utilisent les records `Customers`, `Categories`, `Products` et `Orders`. Leurs champs typés préservent les DTO et les lignes imbriquées lors du passage JSON/gRPC. Les contrôleurs REST exposent toujours des tableaux JSON. Les refus métier utilisent `DomainViolation` avec des détails structurés (`code=VALIDATION`, `message`) pour être traduits en HTTP 400 après le transport distribué.

Le client `orderflow-smoke` autorise le grant password **uniquement pour les scripts de démonstration locaux**. Le client React `orderflow-web` le désactive et impose PKCE S256. Chaque service vérifie lui-même la signature, l'expiration, l'issuer et les rôles du JWT, même après le contrôle de la Gateway. L'issuer reste l'URL publique `localhost:8180`, tandis que la récupération des clés utilise `keycloak:8080` dans Docker.

## Kafka Streams et fiabilité

`OrderCreated` produit un enregistrement d'outbox dans la même transaction MySQL que la projection. Le publisher marque l'enregistrement comme envoyé après l'accusé Kafka. Un échec le laisse disponible pour une nouvelle tentative. Une reprise après envoi avant marquage peut dupliquer un message : le calcul Streams déduplique par `orderId` dans la fenêtre déterminée par le timestamp d'origine.

La topologie utilise des fenêtres fixes de 5 secondes, une tolérance de retard de 10 secondes, une rétention locale d'une heure et `exactly_once_v2`. Les résultats sont exposés par Interactive Queries ; React les relit toutes les 3 secondes. Il s'agit du **nombre et du montant des commandes créées**, et non du chiffre d'affaires encaissé. Les fenêtres vides ne sont pas matérialisées.

Un replay Axon reconstruit les vues sans republier les commandes historiques dans Kafka. Les erreurs de projection sont propagées pour que le tracking processor réessaie au lieu d'avancer silencieusement son token.

## Vérifications et limites

`./mvnw verify` exécute les fixtures Axon (clients, stocks, transitions, remises), les tests JPA de projection/outbox et `TopologyTestDriver` pour les frontières temporelles et les doublons. Le script `smoke.py` complète ces tests sur le système réellement lancé. Les résultats observés sont conservés dans `docs/validation.md`.

Le périmètre privilégie les fonctionnalités importantes du sujet. La création d'une commande vérifie la disponibilité et le stock projeté ; **elle ne réserve ni ne décrémente le stock**. Des commandes concurrentes peuvent donc dépasser le stock disponible. Une saga de réservation/compensation est l'extension à ajouter pour un processus commercial complet. Le stock reste géré explicitement par les commandes Inventory. L'analytics est configuré pour une instance ; plusieurs instances nécessitent le routage des Interactive Queries vers les partitions propriétaires. Les API de liste ne sont pas paginées.

Le POM parent fixe Guava 33.4.8-jre : la version 14 apportée transitivement par Eureka ne fournit pas certaines méthodes utilisées par gRPC/Axon. Cette compatibilité est vérifiée au démarrage réel des services.

Les configurations locales (HTTP, `start-dev`, `ddl-auto=update`, mots de passe de démonstration et endpoints d'administration) servent à l'examen. Un déploiement public demanderait TLS, secrets externes, migrations SQL et filtrage des consoles techniques.

## Rapport et sources d'inspiration

Le dossier `docs` contient le rapport PDF et sa source LaTeX, les diagrammes et les captures de l'application. Les deux dépôts fournis ont guidé l'organisation `commands / aggregates / controllers / events / query / handlers / repositories` et l'intégration de Keycloak :

- [Hafssa-MI — Event Sourcing / CQRS Spring Axon](https://github.com/Hafssa-MI/Event-Sourcing-CQRS-Spring-Axon)
- [Hafssa-MI — OAuth2 / OIDC / Keycloak](https://github.com/Hafssa-MI/S-curit-des-syst-mes-distribu-s---Oauth2-OIDC-Keycloak)
- [Documentation Axon : agrégats](https://docs.axoniq.io/axon-framework-reference/4.11/axon-framework-commands/modeling/aggregate/)
- [Compatibilité Spring Cloud / Spring Boot](https://spring.io/projects/spring-cloud)

L'implémentation adapte ces principes au domaine de l'examen et sépare les six processus Command/Query.

## Rapport et validation

Le [rapport PDF](docs/rapport.pdf), sa [source LaTeX](docs/rapport.tex), les [résultats de validation](docs/validation.md) et les captures de l’application se trouvent dans `docs/`. Le rapport contient les réponses aux onze points du sujet. Une annexe de validation retient 19 captures pertinentes pour 10 vérifications fonctionnelles et techniques, avec les résultats de test associés. Les captures de la page de garde, du rapport et du README en sont exclues.
