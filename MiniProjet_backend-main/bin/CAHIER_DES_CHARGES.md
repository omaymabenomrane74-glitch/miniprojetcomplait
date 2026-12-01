# CAHIER DES CHARGES & CONCEPTION TECHNIQUE
## SYSTÈME DE RÉSERVATION DE SALLES EN LIGNE
### Application Full Stack : Spring Boot 3 • JWT • Angular 17+ • MySQL

---

**Institution :** Institut Supérieur des Études Technologiques de Djerba (ISET Djerba)  
**Département :** Technologies de l'Informatique  
**Module :** Atelier Développement Fullstack  
**Enseignante :** Mme Olfa HAMROUNI  
**Public :** L3 – MDW  
**Année Universitaire :** 2026 – 2027  
**Binôme :** Omayma BEN OMRANE & Nour GOUJA  

---

## 1. Présentation Générale du Projet

### 1.1 Contexte
Dans le cadre du module d'Atelier Développement Fullstack, ce projet consiste à concevoir et développer une application web complète permettant la gestion et la réservation de salles d'événements et de réunions. L'application est articulée autour d'un backend développé avec le framework **Spring Boot 3**, sécurisé par des jetons **JWT (JSON Web Token)** et d'un frontend réactif développé sous **Angular 17+**. Les données sont persistées dans une base de données relationnelle **MySQL**.

### 1.2 Problématique
La gestion traditionnelle des salles (sur papier ou via des feuilles de calcul) engendre fréquemment des conflits d'horaires, un manque de visibilité sur les créneaux disponibles, ainsi que des pertes de temps considérables pour les organisateurs et les administrateurs. Le système proposé vient centraliser les demandes, automatiser la détection des chevauchements d'horaires et fluidifier la validation des réservations.

### 1.3 Objectifs du Projet
- Offrir une interface moderne et intuitive pour consulter les salles disponibles et leur calendrier d'occupation.
- Sécuriser l'accès aux fonctionnalités grâce à une authentification forte par jeton JWT et un hachage des mots de passe par BCrypt.
- Prévenir de façon infaillible les doubles réservations grâce à un contrôle algorithmique strict (retour HTTP 409 Conflict).
- Fournir aux administrateurs un espace dédié pour gérer le parc des salles, valider ou refuser les demandes et gérer les utilisateurs.

---

## 2. Acteurs du Système

| Acteur | Description | Droits et Permissions |
| :--- | :--- | :--- |
| **Visiteur (Non authentifié)** | Tout internaute accédant à l'application. | S'inscrire (`POST /api/auth/register`), se connecter (`POST /api/auth/login`). |
| **Utilisateur (USER)** | Membre authentifié possédant un compte validé. | Consulter la liste des salles, vérifier la disponibilité, créer une réservation, consulter ses réservations, modifier ou annuler ses propres réservations. |
| **Administrateur (ADMIN)** | Gestionnaire disposant de privilèges élevés. | Hérite de tous les droits USER. En plus : Gestion CRUD des salles (création, modification, activation, suppression), validation ou refus des réservations, gestion des utilisateurs. |

---

## 3. Besoins Fonctionnels

### 3.1 Module Authentification & Sécurité
- **Inscription :** Tout visiteur peut créer un compte en renseignant son nom, prénom, email et mot de passe. Le mot de passe est obligatoirement chiffré avec **BCrypt** avant son enregistrement en base.
- **Connexion :** L'utilisateur fournit son email et son mot de passe. Si les identifiants sont corrects, le serveur génère et retourne un jeton signé **JWT** contenant son identifiant, son email et son rôle (`USER` ou `ADMIN`).
- **Déconnexion :** Suppression du jeton stocké côté client (localStorage).

### 3.2 Module Gestion des Salles (CRUD - Réservé ADMIN)
- **Consultation publique :** Accessible aux utilisateurs connectés pour voir les caractéristiques des salles (nom, capacité, localisation, description, image, disponibilité).
- **Ajout d'une salle :** Saisie des informations de la salle avec capacité > 0.
- **Modification :** Mise à jour des caractéristiques d'une salle existante.
- **Suppression :** Suppression d'une salle avec suppression en cascade de ses réservations associées (`ON DELETE CASCADE`).

### 3.3 Module Réservations
- **Demande de réservation :** Choix d'une salle, d'un événement, de la date/heure de début, de la date/heure de fin, et éventuellement du nombre de participants. Statut initial : `EN_ATTENTE`.
- **Contrôle automatique de disponibilité :** Avant l'enregistrement, vérification qu'aucune réservation active (`EN_ATTENTE` ou `CONFIRMEE`) ne chevauche la période demandée.
- **Gestion du statut par l'ADMIN :** Possibilité de passer une réservation au statut `CONFIRMEE` ou `REFUSEE`.
- **Annulation :** L'utilisateur ou l'administrateur peut passer une réservation au statut `ANNULEE`.

### 3.4 Module Calendrier Interactif (FullCalendar)
- Affichage visuel des réservations sous forme de planning hebdomadaire/mensuel avec un code couleur explicite :
  - **Vert :** `CONFIRMEE`
  - **Orange :** `EN_ATTENTE`
  - **Rouge / Gris :** `REFUSEE` ou `ANNULEE`

---

## 4. Règles de Gestion Métier (RG)

| Code | Règle Métier | Comportement & Code HTTP |
| :---: | :--- | :---: |
| **RG1** | La date de fin doit être strictement postérieure à la date de début, et la date de début doit être située dans le futur. | **400 Bad Request** |
| **RG2** | **Non-chevauchement :** Une salle ne peut pas avoir deux réservations actives (`EN_ATTENTE` ou `CONFIRMEE`) dont les créneaux se superposent : `(startA < endB ET endA > startB)`. Les statuts `ANNULEE` et `REFUSEE` sont ignorés. | **409 Conflict** |
| **RG3** | La réservation doit pointer vers une salle existante et active (`disponibilite = true`). | **400 Bad Request** (ou 404 si ID inconnu) |
| **RG4** | Si le nombre de participants est renseigné, il ne doit pas dépasser la capacité maximale de la salle choisie. | **400 Bad Request** |
| **RG5** | Tout endpoint hors `/api/auth/**` exige un jeton JWT valide transmis via l'en-tête `Authorization: Bearer <token>`. | **401 Unauthorized** |
| **RG6** | Les opérations de modification des salles et des comptes utilisateurs sont strictement réservées au rôle `ADMIN`. Un utilisateur `USER` ne peut modifier ou annuler que ses propres réservations. | **403 Forbidden** |

---

## 5. Architecture Technique

### 5.1 Technologies Utilisées
- **Backend :** Spring Boot 3 (Java 17 / 24)
  - Spring Web MVC, Spring Data JPA / Hibernate
  - Spring Security 6 avec filtre JWT personnalisé (`OncePerRequestFilter`)
  - Bibliothèque JJWT (`io.jsonwebtoken`) pour la génération et validation des tokens
  - Lombok pour l'allègement du code
- **Base de données :** MySQL 8+ encodée en `utf8mb4` (support des caractères accentués)
- **Frontend :** Angular 17+ (Architecture par composants, Services HttpClient, AuthInterceptor, Guards de routage)

### 5.2 Organisation en Couches (Style Atelier 1 & 2)
```
com.example.MiniProjet
├── configuration       --> SecurityConfig (règles de sécurité, CORS, BCrypt)
├── controller          --> AuthController, RoomController, ReservationController, UserController
├── dto                 --> RegisterRequest, LoginRequest, AuthResponse
├── model               --> Room, User, Reservation, Role (Enum), StatutReservation (Enum)
├── repository          --> RoomRepository, UserRepository, ReservationRepository
├── security            --> JwtService, JwtAuthenticationFilter, CustomUserDetailsService
└── service             --> AuthService, RoomService, ReservationService, UserService
```

---

## 6. Modèle de Données (Base de Données MySQL)

### Table `users`
| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Identifiant unique de l'utilisateur |
| `nom` | VARCHAR(100) | NOT NULL | Nom de famille |
| `prenom` | VARCHAR(100) | NOT NULL | Prénom |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | Adresse email (sert d'identifiant de connexion) |
| `password` | VARCHAR(255) | NOT NULL | Mot de passe haché par l'algorithme BCrypt |
| `role` | ENUM | NOT NULL, DEFAULT 'USER' | Valeurs : `'USER'`, `'ADMIN'` |

### Table `room`
| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Identifiant unique de la salle |
| `name` | VARCHAR(100) | NOT NULL | Nom de la salle (ex: Salle A) |
| `capacity` | INT | NOT NULL | Capacité d'accueil maximale |
| `location` | VARCHAR(150) | NULL | Étage / Bâtiment |
| `description` | TEXT | NULL | Équipements disponibles |
| `image` | VARCHAR(255) | NULL | Nom ou URL de l'image illustrative |
| `disponibilite` | TINYINT(1) | NOT NULL, DEFAULT 1 | 1 = active/disponible, 0 = inactive |

### Table `reservations`
| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Identifiant unique de la réservation |
| `room_id` | BIGINT | FOREIGN KEY (`room.id`) ON DELETE CASCADE | Salle concernée (index simple, non UNIQUE) |
| `user_id` | BIGINT | FOREIGN KEY (`users.id`) ON DELETE CASCADE | Utilisateur ayant réservé (index simple, non UNIQUE) |
| `event_name` | VARCHAR(150) | NOT NULL | Intitulé ou motif de la réunion |
| `nombre_participants` | INT | NULL | Nombre estimé de personnes |
| `start_date` | DATETIME | NOT NULL | Date et heure de début |
| `end_date` | DATETIME | NOT NULL | Date et heure de fin |
| `status` | ENUM | NOT NULL, DEFAULT 'EN_ATTENTE' | `'EN_ATTENTE'`, `'CONFIRMEE'`, `'ANNULEE'`, `'REFUSEE'` |

---

## 7. Spécification des APIs REST

| Méthode | Endpoint | Accès | Rôle / Fonctionnalité | Code Réponse |
| :---: | :--- | :---: | :--- | :---: |
| `POST` | `/api/auth/register` | Public | Inscription d'un nouvel utilisateur | **201 Created** |
| `POST` | `/api/auth/login` | Public | Authentification et retour du token JWT | **200 OK** |
| `GET` | `/api/rooms` | Authentifié | Lister toutes les salles | **200 OK** |
| `GET` | `/api/rooms/{id}` | Authentifié | Obtenir les détails d'une salle | **200 OK** / 404 |
| `POST` | `/api/rooms` | ADMIN | Ajouter une nouvelle salle | **201 Created** |
| `PUT` | `/api/rooms/{id}` | ADMIN | Modifier une salle existante | **200 OK** / 400 |
| `DELETE` | `/api/rooms/{id}` | ADMIN | Supprimer une salle | **200 OK** / 404 |
| `GET` | `/api/reservations` | Authentifié | USER : ses réservations / ADMIN : toutes | **200 OK** |
| `GET` | `/api/reservations/{id}` | Propriétaire / ADMIN | Consulter le détail d'une réservation | **200 OK** / 403 |
| `POST` | `/api/reservations` | Authentifié | Créer une réservation (détection conflit 409) | **201** / **409** / 400 |
| `PUT` | `/api/reservations/{id}` | Propriétaire / ADMIN | Modifier une réservation | **200** / **409** |
| `DELETE`| `/api/reservations/{id}` | Propriétaire / ADMIN | Annuler une réservation (statut ANNULEE) | **200 OK** |
| `PUT` | `/api/reservations/{id}/status` | ADMIN | Confirmer ou Refuser une demande | **200 OK** |
| `GET` | `/api/reservations/availability` | Authentifié | Vérifier si une salle est libre sur un créneau | **200 OK** |
| `GET` | `/api/users` | ADMIN | Lister tous les utilisateurs inscrits | **200 OK** |
| `DELETE`| `/api/users/{id}` | ADMIN | Supprimer un compte utilisateur | **200 OK** |

---

## 8. Conception UML

### 8.1 Diagramme des Cas d'Utilisation
```mermaid
flowchart LR
    Visitor((Visiteur))
    User((Utilisateur))
    Admin((Administrateur))

    subgraph "Système de Réservation de Salles"
        UC1(S'inscrire)
        UC2(S'authentifier JWT)
        UC3(Consulter les salles)
        UC4(Vérifier disponibilité)
        UC5(Réserver une salle)
        UC6(Consulter / Annuler ses réservations)
        UC7(Gérer les salles CRUD)
        UC8(Valider / Refuser réservations)
        UC9(Gérer les utilisateurs)
    end

    Visitor --> UC1
    Visitor --> UC2

    User --> UC3
    User --> UC4
    User --> UC5
    User --> UC6

    Admin -- Hérite de --> User
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9
```

---

### 8.2 Diagramme de Classes Métier
```mermaid
classDiagram
    class User {
        -Long id
        -String nom
        -String prenom
        -String email
        -String password
        -Role role
        +getAuthorities()
        +getUsername()
    }

    class Room {
        -Long id
        -String name
        -Integer capacity
        -String location
        -String description
        -String image
        -Boolean disponibilite
    }

    class Reservation {
        -Long id
        -String eventName
        -Integer nombreParticipants
        -LocalDateTime startDate
        -LocalDateTime endDate
        -StatutReservation status
    }

    class Role {
        <<enumeration>>
        USER
        ADMIN
    }

    class StatutReservation {
        <<enumeration>>
        EN_ATTENTE
        CONFIRMEE
        ANNULEE
        REFUSEE
    }

    User "1" --> "0..*" Reservation : effectue
    Room "1" --> "0..*" Reservation : concerne
    User ..> Role : possède
    Reservation ..> StatutReservation : possède
```

---

### 8.3 Diagramme de Séquence : Création d'une Réservation et Détection du Conflit 409
```mermaid
sequenceDiagram
    autonumber
    actor U as Utilisateur (Angular)
    participant F as JwtFilter
    participant C as ReservationController
    participant S as ReservationService
    participant R as ReservationRepository
    participant DB as Base MySQL

    U->>F: POST /api/reservations (Header Bearer Token)
    F->>F: Vérifier signature et expiration JWT
    F->>C: Transmettre la requête au Controller
    C->>S: createReservation(reservation, currentUser)
    S->>S: Contrôler RG1 (dates valides) et RG4 (capacité)
    S->>R: existsOverlapping(roomId, start, end)
    R->>DB: Requête SELECT COUNT avec chevauchement
    DB-->>R: Résultat (count > 0 ?)
    R-->>S: true (conflit) ou false (libre)

    alt Conflit d'horaires détecté (count > 0)
        S-->>C: throw IllegalStateException("Salle déjà réservée")
        C-->>U: HTTP 409 Conflict ("Salle déjà réservée pour ce créneau")
    else Salle disponible (count == 0)
        S->>R: save(reservation avec status EN_ATTENTE)
        R->>DB: INSERT INTO reservations
        DB-->>R: Confirmation ID
        R-->>S: Reservation enregistrée
        S-->>C: Reservation
        C-->>U: HTTP 201 Created (Détails de la réservation)
    end
```

---

## 9. Répartition du Travail au sein du Binôme

Conformément à la proposition d'organisation :

| Axe de travail | Étudiant 1 (Omayma BEN OMRANE) | Étudiant 2 (Nour GOUJA) |
| :--- | :--- | :--- |
| **Backend** | Module Salles (`RoomService`, `RoomController`, gestion des photos et capacités) | Module Réservations (`ReservationService`, détection du chevauchement 409, `UserService`) |
| **Sécurité JWT** | `JwtService`, `JwtAuthenticationFilter`, hachage des mots de passe BCrypt | `SecurityConfig`, règles d'accès selon les rôles, `CustomUserDetailsService` |
| **Frontend Angular** | Pages Réservations (Formulaire de saisie, gestion des erreurs 409, page "Mes Réservations") | Pages Salles (Catalogue, filtres), Calendrier FullCalendar, Dashboard Admin |
| **Rapport & Oral** | Rédaction commune, explications des diagrammes UML et préparation des questions techniques individuelles |
