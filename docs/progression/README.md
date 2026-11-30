# Progression illustrée par commit

Chaque étape associe une capture de la fonctionnalité à une capture de son test, avec les résultats structurés consultables.

**Contexte des preuves :** captures et tests collectés sur la version finale le 30 novembre 2026, puis rattachés aux étapes correspondantes. Ils ne sont pas des captures contemporaines des commits historiques. Les dates réelles de vérification figurent dans les fichiers de résultats.

Les tests Java ont été relancés : **34 tests, 0 échec, 0 erreur, 0 ignoré**. Le parcours distribué réel valide **8 scénarios**. Les lectures et écritures utilisent la Gateway, Keycloak, Axon Server, MySQL et Kafka.

| Étape | Fonctionnalité ou correctif | Captures et résultats |
|---|---|---|
| 01 | Fondations Maven et agrégats | [Fiche](./01.md) · [Fonctionnalité](images/01-function.png) · [Test](images/01-test.png) |
| 02 | Routage et sécurité des services | [Fiche](./02.md) · [Fonctionnalité](images/02-function.png) · [Test](images/02-test.png) |
| 03 | Frontend React et authentification | [Fiche](./03.md) · [Fonctionnalité](images/03-function.png) · [Test](images/03-test.png) |
| 04 | Erreurs métier distribuées | [Fiche](./04.md) · [Fonctionnalité](images/04-function.png) · [Test](images/04-test.png) |
| 05 | Rapport et parcours de démonstration | [Fiche](./05.md) · [Fonctionnalité](images/05-function.png) · [Test](images/05-test.png) |
| 06 | Compatibilité Axon et gRPC | [Fiche](./06.md) · [Fonctionnalité](images/06-function.png) · [Test](images/06-test.png) |
| 07 | Lisibilité du catalogue React | [Fiche](./07.md) · [Fonctionnalité](images/07-function.png) · [Test](images/07-test.png) |
| 08 | Démarrage progressif et disponibilité | [Fiche](./08.md) · [Fonctionnalité](images/08-function.png) · [Test](images/08-test.png) |
| 09 | Listes typées et réponses de lecture | [Fiche](./09.md) · [Fonctionnalité](images/09-function.png) · [Test](images/09-test.png) |
| 10 | Stockage Kafka et fenêtres de cinq secondes | [Fiche](./10.md) · [Fonctionnalité](images/10-function.png) · [Test](images/10-test.png) |
| 11 | Projection MySQL et outbox | [Fiche](./11.md) · [Fonctionnalité](images/11-function.png) · [Test](images/11-test.png) |
| 12 | Formulaires adaptés au mobile | [Fiche](./12.md) · [Fonctionnalité](images/12-function.png) · [Test](images/12-test.png) |
| 13 | Rapport final et résultats de validation | [Fiche](./13.md) · [Fonctionnalité](images/13-function.png) · [Test](images/13-test.png) |
| 14 | Captures et documentation du README | [Fiche](./14.md) · [Fonctionnalité](images/14-function.png) · [Test](images/14-test.png) |

Les sorties JSON et les noms des tests sont fournis dans `results/`. Les captures de test affichent ces résultats réels, sans exposer de JWT ni de mot de passe.
