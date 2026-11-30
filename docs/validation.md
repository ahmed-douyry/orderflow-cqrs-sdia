# Validation d’OrderFlow

Vérifications effectuées le 30 novembre 2026 sur JDK 21, avec la pile Docker locale et de vraies API. Les horodatages exacts et les résultats structurés figurent dans [validation-evidence.json](validation-evidence.json) et [smoke-result.json](smoke-result.json).

| Vérification | Résultat observé |
|---|---|
| Réacteur Maven, parent et 12 modules | `mvn verify` réussi ; 34 tests, aucun échec, erreur ou test ignoré |
| Correctif de projection MySQL | `mvn -pl order-query-service -am verify` réussi ; création et lecture des commandes dans MySQL vérifiées ensuite par le smoke test |
| React / TypeScript / Vite | Build de production réussi, également dans l’image Docker finale |
| Audit npm | 0 vulnérabilité signalée lors de l’audit |
| Docker Compose | Configuration valide ; 15 conteneurs en fonctionnement ; initialisation du volume Kafka terminée avec le code 0 |
| Eureka | Les 8 applications clientes sont enregistrées avec le statut UP |
| Parcours distribué | Les 8 scénarios de `scripts/smoke.py` passent via la Gateway |
| Stock | Retrait jusqu’à zéro → OUT_OF_STOCK ; réapprovisionnement → AVAILABLE ; états PRODUCTION puis AVAILABLE vérifiés |
| React ADMIN | Création d’une commande de 2 claviers à 890 MAD, remise de 10 %, total projeté de 1 602 MAD ; passage à ACTIVATED |
| React USER | Connexion viewer, 8 produits consultables, aucun bouton de création ou de gestion ; console sans erreur ni avertissement |
| Responsive | Contrôle des largeurs 1440, 768 et 390 px ; navigation mobile et formulaires vérifiés |

## Parcours de bout en bout

Le script vérifie : accès anonyme refusé (401), lecture USER autorisée (200), écriture USER refusée (403), création et projection d’un client, catégorie et produit persistés, refus d’un stock négatif (400), commande avec total exact de 180,90 MAD, transition interdite refusée et cycle complet jusqu’à DELIVERED. Il vérifie enfin la présence de cette commande dans une fenêtre Kafka de 5 secondes, avec son nombre et son montant.

Les tests Java couvrent aussi la sérialisation JSON/gRPC des listes typées, les détails des erreurs distribuées, la compatibilité Guava/gRPC, les agrégats, la projection JPA et l’outbox. Le test Kafka injecte un doublon pour vérifier la déduplication et les frontières des fenêtres.

## Correctifs vérifiés sur la pile réelle

- Identité Axon stable après recréation du conteneur ; conservation des volumes existants.
- Droits du volume Kafka préparés par un conteneur d’initialisation, broker exécuté avec son utilisateur standard.
- Heap Kafka de 256 Mo et tampon du log cleaner de 32 Mo pour ce poste de démonstration.
- Colonne SQL `order_lines`, évitant le mot réservé MySQL `lines`.
- Bibliothèque `libstdc++` installée dans l’image analytics pour le moteur natif RocksDB.
- Réponses Axon enveloppées dans des records typés et erreurs métier transportées dans les détails Axon.
- Fenêtres de formulaire contraintes à la largeur disponible sur mobile.

## Périmètre et limites

La création d’une commande vérifie le stock projeté, sans réserver ni décrémenter le stock. Une réservation concurrente garantie demanderait une saga complémentaire. Les listes ne sont pas paginées ; l’analytics utilise une seule instance. Les identifiants et secrets fournis sont des comptes de démonstration locale.

## Reproduire

```bash
./mvnw clean verify
bash scripts/start-docker.sh
python3 scripts/smoke.py
python3 scripts/seed-demo.py
```

Le smoke test ajoute des données distinctes à chaque exécution. Le jeu de démonstration est idempotent sur les noms des clients et produits ; les volumes gardent les données.
