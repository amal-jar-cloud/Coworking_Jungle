# Coworking Jungle

Application répartie de réservation d'espaces de coworking : postes de travail (hot desk), bureaux privés, salles de réunion et espaces événementiels. Les membres réservent un créneau, voient quels services sont inclus ou payants, et paient en dinars tunisiens (TND).

Projet réalisé dans le cadre du mini-projet « Services orientés XML, SOAP et REST ».

> **Origine du code.** Le cœur de réservation (services RMI, recherche JNDI, événements JMS durables, PostgreSQL avec capacité en sièges) et la passerelle Spring Boot ont été développés auparavant dans un projet personnel et sont réutilisés ici comme base. Le service SOAP de réservation, la couche XML/XSD/XPath, l'interface, la charte graphique et les règles de catégories ont été développés pour ce cours.

## Architecture

| Composant | Technologie | Rôle | Port |
|---|---|---|---|
| Interface web | Angular 21 | Parcours membre et catalogue | 4200 |
| Passerelle REST | Spring Boot 4, JWT | API JSON pour le navigateur | 8080 |
| Service SOAP | JAX-WS, JAXB | Contrat WSDL pour la réservation | 8090 |
| Cœur de service | RMI, JNDI, JDBC | Règles métier, verrous, capacité | 1099 / 1100 |
| Notifications | JMS (Artemis) | Événements durables | 61616 |
| Base de données | PostgreSQL 17 | Stockage | 5432 |
| Export XML | JAXB, XSD, XPath | Export et validation des réservations | n/a |

Le service SOAP et la passerelle REST appellent le cœur par RMI, localisé par JNDI. Le cœur publie chaque réservation confirmée sur un topic JMS après validation en base.

## Prérequis

- JDK 17, Maven (ou celui fourni par IntelliJ)
- Docker, dans une machine virtuelle Linux ou sur l'hôte
- Node.js 22 ou plus récent, pour l'interface
- IntelliJ IDEA (recommandé)

## Installation

### 1. Infrastructure

```bash
cd infra
cp .env.example .env        # modifier les mots de passe si besoin
docker compose up -d
docker compose ps           # postgres doit être « healthy »
```

### 2. Base de données

Le schéma est créé automatiquement au démarrage de `RmiServerMain`. Pour charger les données de test :

```bash
docker exec -i srms-postgres psql -U srms -d srms < scripts/test-data.sql
docker exec -i srms-postgres psql -U srms -d srms < scripts/workspace-prices-amenities.sql
```

Pour créer un administrateur (propriétaire), à exécuter par l'exploitant du système :

```bash
docker exec srms-postgres psql -U srms -d srms -c "UPDATE users SET category='OWNER', role='ADMIN' WHERE email='vous@exemple.tn';"
```

### 3. Lancement, dans cet ordre

1. `com.smartreservation.server.RmiServerMain` : crée le schéma, lie les services RMI. Message attendu : `Bound reservation, resource, user and health services. JMS publisher ready.`
2. `com.smartreservation.notification.NotificationServiceMain` : écoute l'abonnement durable.
3. `com.smartreservation.api.BackendApiApplication` : passerelle REST sur le port 8080.
4. `com.coworkingjungle.soap.BookingSoapServer` : service SOAP. WSDL : `http://localhost:8090/ws/booking?wsdl`.
5. Interface :

```bash
cd frontend
npm install
npx ng serve --proxy-config proxy.conf.json
```

Ouvrir `http://localhost:4200`.

Variables d'environnement utiles : `SRMS_DB_URL`, `SRMS_DB_USER`, `SRMS_DB_PASSWORD`, `SRMS_RMI_HOST`, `SRMS_ARTEMIS_URL`, `SRMS_UNIVERSITY_DOMAIN` (par défaut `uvt.tn`), `SRMS_JWT_SECRET` (à définir hors développement).

## Services

### REST (passerelle, JSON)

| Méthode | Chemin | Accès | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Inscription (étudiant, freelance, membre externe) |
| POST | `/api/auth/login` | public | Obtenir un jeton |
| GET | `/api/resources` | public | Liste des espaces (filtres possibles) |
| GET | `/api/resources/{id}` | public | Un espace |
| POST, PUT | `/api/resources` | administrateur | Créer, modifier |
| DELETE | `/api/resources/{id}` | administrateur | Supprimer (refusé si l'espace a des réservations) |
| PATCH | `/api/resources/{id}/status` | administrateur | Changer l'état |
| GET | `/api/amenities` | public | Liste des services |
| GET | `/api/resources/{id}/amenities` | public | Services d'un espace |
| GET | `/api/reservations/free-seats` | public | Sièges libres sur une période |
| POST | `/api/reservations` | membre | Réserver |
| GET | `/api/reservations/mine` | membre | Mes réservations |
| DELETE | `/api/reservations/{id}` | propriétaire ou administrateur | Annuler |
| GET | `/api/reservations/by-resource/{id}` | membre | Créneaux pris (noms cachés aux autres) |
| GET | `/api/activity` | membre (les siens) ou administrateur (tous) | Activité récente |
| GET | `/api/admin/reservations` | administrateur | Toutes les réservations |

Codes HTTP : 201 à la création, 204 à la suppression, 400 pour une donnée invalide, 401 sans jeton, 403 sans droit, 404 si absent, 409 en cas de conflit de capacité, 503 si le cœur est indisponible.

### SOAP (`BookingService`)

Opérations : `createBooking`, `cancelBooking`, `getFreeSeats`. Les erreurs sont des `BookingFault` avec un code : `CAPACITY_EXCEEDED`, `RESOURCE_NOT_FOUND`, `USER_NOT_FOUND`, `INVALID_REQUEST`, `BOOKING_NOT_FOUND`, `FORBIDDEN`, `SERVICE_UNAVAILABLE`.

Le client généré à partir du WSDL se trouve dans `soap-service/src/main/java/com/coworkingjungle/soap/client`. Il a été produit avec `wsimport` (outil JAX-WS).

### XML

```bash
# depuis IntelliJ : XmlDemo, répertoire de travail = xml-service
```

Génère `xml-service/samples/bookings.xml`, valide le fichier contre `bookings.xsd`, rejette `invalid-bookings.xml`, puis exécute les requêtes XPath.

## Règles métier

- Une réservation n'est acceptée que si les sièges demandés tiennent dans la capacité restante sur la période (verrou de ligne PostgreSQL).
- Catégories : les étudiants doivent fournir une adresse universitaire. Limite par réservation : 8 heures pour les étudiants, 8 pour les freelances, 4 pour les membres externes, 8 pour les professeurs. Fenêtre de réservation : 7 jours pour les étudiants et les membres externes, 14 pour les freelances, 30 pour les professeurs.
- Les catégories professeur, personnel et propriétaire sont attribuées par l'exploitant, jamais à l'inscription.
- Les membres voient quand un espace est pris, mais seuls le titulaire et l'administrateur voient le nom.

## Tests

| Critère | Commande | Résultat attendu |
|---|---|---|
| Tests unitaires et de concurrence | `mvn verify` | `Tests run: 3, Failures: 0` pour le cœur |
| CRUD REST et codes HTTP | `.\scripts\crud-test.ps1` | `Result: 13 passed, 0 failed` |
| WSDL | `http://localhost:8090/ws/booking?wsdl` | Contrat XML avec 3 opérations |
| Client SOAP | `SoapClientDemo` | Réservation, faute `CAPACITY_EXCEEDED`, annulation |
| XML / XSD / XPath | `XmlDemo` | `VALID` puis `INVALID`, puis résultats XPath |

## Limites connues

- Les services complémentaires choisis (Wi-Fi, café, moniteur) sont affichés et chiffrés dans le récapitulatif, mais ne sont pas enregistrés avec la réservation.
- La publication d'un événement JMS n'est pas transactionnelle avec la validation en base : si le broker est indisponible, la réservation est conservée mais l'événement est perdu (un avertissement est journalisé). Un patron « outbox » corrigerait ce point.
- Le client RMI ne fait pas de nouvelle tentative automatique ; il invalide son cache et renvoie 503.
- La majoration de prix par catégorie est documentée mais pas encore appliquée au paiement, car le jeton ne contient pas la catégorie.
- Le jeton est stocké dans le stockage local du navigateur, acceptable pour une démonstration.
- Pas d'envoi de courriel réel : le service de notification compose le message et l'affiche.

## Crédits

Photographie aérienne de la jungle : utilisée sous la licence de son auteur (à compléter avant publication).

## Auteure

Hope, projet de services orientés XML, SOAP et REST.