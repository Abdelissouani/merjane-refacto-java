### Consignes: 
* Ignorez les migrations BDD
* Ne pas modifier les classes qui ont un commentaire: `// WARN: Should not be changed during the exercise
`
* Pour lancer les tests (depuis le sous-répertoire `api`) :
  * unitaires: `mvnw test`
  * integration: `mvnw integration-test`
  * tous: `mvnw verify`

### Architecture après refactoring

Flux d'une commande : `OrderController` → `OrderService` → `ProductOrderProcessor` → un `ProductOrderHandler` par type de produit → `ProductService` → `ProductRepository` / `NotificationService`.

| Couche | Package | Responsabilité |
|---|---|---|
| Web | `controllers` | Expose `POST /orders/{orderId}/processOrder`, convertit les exceptions métier en réponses HTTP (404 si la commande n'existe pas). |
| Application | `services.implementations` | `OrderService` : charge la commande et traite chaque produit dans une seule transaction. |
| Règles métier | `services.implementations.product` | Un handler par type (`Normal`, `Seasonal`, `Expirable`) décide de l'issue ; `ProductService` l'applique (vente, notification, mise hors vente). |
| Domaine | `entities` | `Product` porte les règles de stock, de saison et de péremption ; `ProductType` remplace les chaînes de caractères. |
| Persistance | `repositories` | Repositories Spring Data, typés avec le bon identifiant (`Long`). |

* Ajouter un type de produit = ajouter une valeur à `ProductType` et un `ProductOrderHandler`. L'application refuse de démarrer si un type n'a pas de handler.
* La date du jour vient d'un bean `Clock`, ce qui rend les règles de dates testables de façon déterministe.
* `ArchitectureTest` (ArchUnit) vérifie automatiquement la séparation des couches.

Comportements existants conservés à l'identique (figés par les tests) et qui mériteraient une validation métier :
* Une saison est ouverte **strictement** entre ses dates de début et de fin : le jour de début, un produit en stock n'est pas vendu et un délai est annoncé.
* Un produit `EXPIRABLE` non périmé mais en rupture de stock déclenche une notification d'**expiration**, et non de délai.
