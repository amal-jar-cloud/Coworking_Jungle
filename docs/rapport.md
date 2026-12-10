---
title: "Coworking Jungle : application orientée services (XML, SOAP, REST)"
lang: fr
---

# 1. Présentation du sujet

Coworking Jungle permet de réserver des espaces de travail partagés : postes de travail, bureaux privés, salles de réunion et espaces événementiels. Un membre choisit un espace, une date, une plage horaire, un nombre de sièges et des services complémentaires, puis paie en dinars tunisiens (TND).

Le problème traité est la **cohérence des réservations** lorsque plusieurs personnes réservent le même espace en même temps, et la **visibilité** de ce qui est pris sans révéler l'identité des autres membres.

# 2. Utilisateurs et originalité

| Utilisateur | Rôle | Besoin |
|---|---|---|
| Étudiant | Membre (adresse universitaire exigée) | Réserver une salle d'étude, tarif réduit |
| Freelance | Membre | Réserver un poste de travail |
| Membre externe | Membre | Réserver une salle, durée limitée |
| Professeur | Attribué par l'exploitant | Réserver une salle de cours, délai plus long |
| Personnel | Attribué par l'exploitant | Gérer les espaces |
| Propriétaire | Administrateur | Gérer le catalogue et voir toutes les réservations |

L'originalité tient à trois points : les règles de capacité en sièges, appliquées par verrou de ligne ; les règles par catégorie (durée, fenêtre de réservation) ; et la confidentialité des réservations.

# 3. Architecture

La solution se compose de quatre services qui communiquent sur le réseau :

- l'interface Angular, qui parle en REST et JSON à la passerelle ;
- la passerelle Spring Boot, qui gère l'authentification et traduit les erreurs en codes HTTP ;
- le service SOAP `BookingService`, qui expose la réservation sous forme de contrat WSDL ;
- le cœur RMI, qui contient les règles métier et accède à PostgreSQL.

Un bus JMS (Artemis) transporte les événements « réservation créée » et « réservation annulée » vers un abonné durable.

La séparation en couches est la suivante : modèle (`common`, DTO et contrats), métier (`rmi-server`, services et verrous), service (passerelle REST et service SOAP), présentation (Angular).

# 4. Choix technologiques

| Besoin | Choix | Justification |
|---|---|---|
| Réservation | SOAP, JAX-WS | Opération avec contrat strict et fautes typées |
| Catalogue | REST, JSON | Ressources nommées par URI, verbes HTTP adaptés |
| Export | JAXB, XSD, XPath | Données structurées, validation formelle |
| Base | PostgreSQL | Contraintes, verrous de ligne, types temporels |
| Interface | Angular | Composants et signaux, rendu réactif |
| Messages | Artemis (JMS) | Découplage et abonnement durable |

Le choix de SOAP pour la réservation tient à son contrat (WSDL) et à ses fautes (`BookingFault`), utiles pour un client qui doit savoir précisément pourquoi une réservation est refusée. Le catalogue, plus simple à consulter, est en REST.

# 5. Services SOAP

Le service `BookingService` expose trois opérations : `createBooking`, `cancelBooking` et `getFreeSeats`. Il est publié avec `Endpoint.publish` et sa description (WSDL) est accessible à l'adresse `/ws/booking?wsdl`.

Cycle de vie vérifié :

1. **Exposition** par annotations : `@WebService`, `@WebMethod`, `@WebParam`, `@WebFault`.
2. **Publication** : le serveur écoute sur le port 8090 et sert le WSDL.
3. **Consultation du contrat** : WSDL et schéma généré (captures jointes).
4. **Consommation** : un client généré avec `wsimport` appelle l'opération et intercepte la faute.
5. **Test** : SoapUI, requêtes de réservation, de faute et d'annulation.
6. **Échanges** : les objets sont convertis en XML par JAXB.

# 6. Services REST

La passerelle expose les ressources `/api/resources`, `/api/reservations`, `/api/amenities`, `/api/activity` et `/api/admin/reservations`. Les écritures sur les espaces sont réservées aux administrateurs. Le CRUD complet est testé automatiquement par le script `crud-test.ps1`, qui contrôle chaque code HTTP.

# 7. XML, XSD et XPath

- **JAXB** sérialise la liste des réservations en `bookings.xml`.
- **XSD** (`bookings.xsd`) contraint les valeurs : statut limité à `CONFIRMED` et `CANCELLED`, sièges entiers positifs, dates au format `xs:dateTime`.
- **JAXP** valide le fichier. Un fichier volontairement invalide (statut inconnu, zéro siège) est rejeté.
- **XPath** répond à des questions : nombre de réservations confirmées, total des sièges réservés, espaces réservés par une personne donnée.

Limite connue : XSD 1.0 ne peut pas vérifier que la fin est postérieure au début ; cette règle est appliquée par le cœur.

# 8. Interface

L'interface contient quatre cartes sur une photographie de jungle : le compte et la sélection du lieu, la réservation (dates, types, horaires, services), le récapitulatif avec le total en TND, et le plan du site où chaque marqueur représente un espace. Un marqueur libre, sélectionné ou pris change de couleur selon la disponibilité en temps réel.

# 9. Tests et preuves

| Critère | Test | Résultat |
|---|---|---|
| XML / XSD / XPath | Validation de deux fichiers et requêtes | Valide, invalide rejeté, résultats conformes |
| SOAP | WSDL, création, faute, annulation | Conforme au contrat |
| REST et CRUD | `crud-test.ps1` | 13 contrôles réussis |
| Concurrence | 20 requêtes simultanées sur un espace d'un siège | Une seule réservation acceptée |
| Règles par catégorie | Inscription sans adresse universitaire, réservation trop longue ou trop lointaine | Refus avec message explicite |

Les captures d'écran sont dans `docs/screenshots/`.

# 10. Services web et applications réparties

Une application répartie fait coopérer des composants situés sur des machines différentes. Les services web répondent à ce besoin par une interface indépendante du langage : le **WSDL** est le contrat, le **proxy** côté client (généré par `wsimport`) traduit les appels en messages SOAP, et le **squelette** côté serveur (ici la classe `BookingSoapService`) reçoit les messages et exécute l'opération. Les **ressources REST** jouent le même rôle pour le catalogue, avec des URI et des verbes HTTP.

Par rapport aux middlewares du cours : **RMI** est lié à Java et suppose un client Java ; **CORBA** est indépendant du langage mais lourd à déployer. Les services web (SOAP et REST) utilisent HTTP et XML ou JSON, ce qui facilite l'interopérabilité avec des clients variés. Dans cette solution, RMI reste utilisé à l'intérieur, entre la passerelle et le cœur, où les deux côtés sont en Java ; les services web sont exposés à l'extérieur.

# 11. Limites et perspectives

- Enregistrement des services complémentaires avec la réservation.
- Publication d'événements transactionnelle (patron outbox).
- Nouvelles tentatives et délais d'attente dans le client RMI.
- Application de la majoration de prix par catégorie au paiement.
- Authentification SOAP par jeton, comme pour REST.

# 12. Conclusion

Le projet répond aux exigences du cours : des données modélisées en XML validées par XSD, un service SOAP complet de la publication à la consommation, un service REST connecté à une base avec un CRUD testé, une interface graphique, et une explication du lien entre services web et applications réparties.