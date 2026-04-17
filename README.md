# 🛒 Commerce en Ligne - API REST

API REST de gestion e-commerce développée avec **Spring Boot**, **JPA/Hibernate**, **MySQL** et **Docker**.

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.3-green?style=for-the-badge&logo=spring-boot)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)
![Docker](https://img.shields.io/badge/Docker-✓-blue?style=for-the-badge&logo=docker)
![JUnit](https://img.shields.io/badge/JUnit_5-Tests-red?style=for-the-badge&logo=junit5)

---

## 📋 Table des matières

- [Présentation](#-présentation)
- [Fonctionnalités](#-fonctionnalités)
- [Technologies utilisées](#-technologies-utilisées)
- [Architecture du projet](#-architecture-du-projet)
- [Modèle de données](#-modèle-de-données)
- [Prérequis](#-prérequis)
- [Installation et lancement](#-installation-et-lancement)
- [API Endpoints](#-api-endpoints)
- [Exemples de requêtes](#-exemples-de-requêtes)
- [Tests unitaires](#-tests-unitaires)
- [Captures d'écran](#-captures-décran)
- [Structure des packages](#-structure-des-packages)
- [Auteur](#-auteur)

---

## 📖 Présentation

Ce projet est une **API REST** de gestion e-commerce permettant de gérer :

- Les **Produits** (référence, nom, stock)
- Les **Achats** (approvisionnement → stock augmente)
- Les **Ventes** (distribution → stock diminue avec vérification)

L'application suit l'architecture **en couches** (Entity → DTO → Mapper → Repository → Service → Controller) et inclut des **tests unitaires** complets avec JUnit 5 et Mockito.

---

## ✨ Fonctionnalités

### Gestion des Produits (CRUD)
- ✅ Créer un produit avec référence unique
- ✅ Lister tous les produits
- ✅ Rechercher par ID ou par référence
- ✅ Modifier un produit
- ✅ Supprimer un produit
- ✅ Validation des données (@NotBlank, @Min, etc.)

### Gestion des Achats (CRUD + Stock)
- ✅ Créer un achat → **stock augmente automatiquement**
- ✅ Modifier un achat → stock ajusté
- ✅ Supprimer un achat → **stock rétabli automatiquement**
- ✅ Lister par produit

### Gestion des Ventes (CRUD + Stock)
- ✅ Créer une vente → **stock diminue automatiquement**
- ✅ **Vérification du stock suffisant** avant validation
- ✅ Modifier une vente → stock ajusté
- ✅ Supprimer une vente → **stock rétabli automatiquement**
- ✅ Lister par produit

### Technique
- ✅ Architecture en couches (Entity, DTO, Mapper, Repository, Service, Controller)
- ✅ Pattern DTO / Mapper
- ✅ Gestion centralisée des exceptions (GlobalExceptionHandler)
- ✅ Validation avec Bean Validation
- ✅ Logs avec SLF4J / Logback
- ✅ Tests unitaires (JUnit 5 + Mockito)
- ✅ Dockerisation complète (Spring Boot + MySQL)
- ✅ API RESTful avec codes HTTP appropriés

---

## 🛠 Technologies utilisées

| Technologie | Version | Rôle |
|---|---|---|
| **Java** | 17 | Langage de programmation |
| **Spring Boot** | 3.2.3 | Framework principal |
| **Spring Data JPA** | 3.2.3 | Accès aux données (ORM) |
| **Spring Web** | 3.2.3 | API REST |
| **Spring Validation** | 3.2.3 | Validation des données |
| **Hibernate** | 6.4 | ORM (mapping objet-relationnel) |
| **MySQL** | 8.0 | Base de données |
| **Lombok** | 1.18 | Réduction du code boilerplate |
| **JUnit 5** | 5.10 | Tests unitaires |
| **Mockito** | 5.10 | Mocking pour les tests |
| **AssertJ** | 3.25 | Assertions fluides |
| **Docker** | Latest | Conteneurisation |
| **Maven** | 3.9 | Build et gestion des dépendances |

---

## 🏗 Architecture du projet

### Architecture en couches

```
Requête HTTP (JSON)
    │
    ▼
┌──────────────────┐
│   CONTROLLER     │  → @RestController
│   (API REST)     │  → Reçoit les requêtes HTTP
└────────┬─────────┘  → Validation (@Valid)
         │            → Retourne ResponseEntity
         ▼
┌──────────────────┐
│    SERVICE       │  → @Service
│  (Logique métier)│  → Règles business
└────────┬─────────┘  → Gestion du stock
         │            → @Transactional
         ▼
┌──────────────────┐
│    MAPPER        │  → @Component
│ (Convertisseur)  │  → Entity ↔ DTO
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│   REPOSITORY     │  → @Repository
│     (DAO)        │  → extends JpaRepository
└────────┬─────────┘  → Requêtes auto-générées
         │
         ▼
┌──────────────────┐
│    ENTITY        │  → @Entity
│   (Modèle)       │  → Mapping JPA
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│     MySQL        │  → Base de données
└──────────────────┘
```

### Comparaison avec le projet JSP/Servlet

```
┌─────────────────────────┬──────────────────────────┐
│    JSP/Servlet           │    Spring Boot            │
├─────────────────────────┼──────────────────────────┤
│ HttpServlet              │ @RestController           │
│ doGet() / doPost()       │ @GetMapping / @PostMapping│
│ GenericDAO (manuel)      │ JpaRepository (auto)      │
│ HibernateUtil            │ Auto-configuré            │
│ hibernate.cfg.xml        │ application.properties    │
│ web.xml                  │ Pas nécessaire            │
│ Tomcat externe           │ Tomcat embarqué           │
│ WAR                      │ JAR exécutable            │
│ Filtres manuels          │ Spring Security (option)  │
│ Pas de tests             │ JUnit 5 + Mockito         │
└─────────────────────────┴──────────────────────────┘
```

### Architecture Docker

```
┌──────────────── Docker ─────────────────┐
│                                         │
│  ┌─────────────┐    ┌─────────────┐    │
│  │  Spring Boot │    │   MySQL     │    │
│  │  Port 8080   │───▶│  Port 3306  │    │
│  │  (API REST)  │    │             │    │
│  └─────────────┘    └─────────────┘    │
│        │                    │           │
└────────┼────────────────────┼───────────┘
         │                    │
    Port 8080            Port 3307
         │                    │
    localhost:8080       localhost:3307
```

---

## 📊 Modèle de données

### Diagramme des entités

```
┌───────────────────┐
│     PRODUITS      │
├───────────────────┤
│ id (PK)           │
│ ref (UNIQUE)      │
│ name              │
│ stock             │
│ created_at        │
│ updated_at        │
└────────┬──────────┘
         │
         │ 1:N
         │
    ┌────┴────────────┐
    │                 │
┌───▼──────────┐  ┌──▼───────────┐
│   ACHATS     │  │    VENTES    │
├──────────────┤  ├──────────────┤
│ id (PK)      │  │ id (PK)      │
│ date_p       │  │ date_p       │
│ quantity     │  │ quantity     │
│ product_id   │  │ product_id   │
│ created_at   │  │ created_at   │
└──────────────┘  └──────────────┘
```

### Description des entités

| Entité | Champs | Description |
|---|---|---|
| **Produits** | `ref` (String unique), `name` (String), `stock` (Double) | Produits en stock |
| **Achats** | `id` (Long), `dateP` (Date), `quantity` (Double), `product` (Produits) | Achats (approvisionnement) |
| **Ventes** | `id` (Long), `dateP` (Date), `quantity` (Double), `product` (Produits) | Ventes (distribution) |

### Règles métier du stock

| Opération | Effet sur le stock | Vérification |
|---|---|---|
| **Achat** (création) | Stock **+ quantité** | Aucune |
| **Achat** (suppression) | Stock **- quantité** | Aucune |
| **Vente** (création) | Stock **- quantité** | ⚠️ Stock suffisant |
| **Vente** (suppression) | Stock **+ quantité** | Aucune |

---

## 📋 Prérequis

| Outil | Version | Lien |
|---|---|---|
| **Java JDK** | 17+ | [adoptium.net](https://adoptium.net/) |
| **Maven** | 3.9+ | [maven.apache.org](https://maven.apache.org/) |
| **Docker Desktop** | Latest | [docker.com](https://www.docker.com/products/docker-desktop/) |
| **Git** | Latest | [git-scm.com](https://git-scm.com/) |
| **Postman** (optionnel) | Latest | [postman.com](https://www.postman.com/) |

---

## 🚀 Installation et lancement

### 1. Cloner le projet

```bash
git clone https://github.com/TON_USERNAME/commerce-en-ligne.git
cd commerce-en-ligne
```

### 2. Option A : Lancer avec Docker (RECOMMANDÉ)

```bash
# Construire et démarrer
docker-compose up --build -d

# Vérifier
docker-compose ps

# Voir les logs
docker-compose logs -f app
```

### 3. Option B : Lancer sans Docker (MySQL local requis)

```bash
# Créer la base de données MySQL
mysql -u root -p -e "CREATE DATABASE commerce_db;"

# Lancer l'application
mvn spring-boot:run
```

### 4. Accès

| Service | URL |
|---|---|
| **API REST** | [http://localhost:8080/api](http://localhost:8080/api) |
| **MySQL** (direct) | `localhost:3307` (Docker) ou `localhost:3306` (local) |

### 5. Arrêter

```bash
# Avec Docker
docker-compose down        # Garder les données
docker-compose down -v     # Supprimer les données
```

---

## 📡 API Endpoints

### Produits

| Méthode | URL | Description | Body |
|---|---|---|---|
| `GET` | `/api/produits` | Liste tous les produits | - |
| `GET` | `/api/produits/{id}` | Produit par ID | - |
| `GET` | `/api/produits/ref/{ref}` | Produit par référence | - |
| `GET` | `/api/produits/count` | Nombre de produits | - |
| `POST` | `/api/produits` | Créer un produit | ✅ JSON |
| `PUT` | `/api/produits/{id}` | Modifier un produit | ✅ JSON |
| `DELETE` | `/api/produits/{id}` | Supprimer un produit | - |

### Achats

| Méthode | URL | Description | Body |
|---|---|---|---|
| `GET` | `/api/achats` | Liste tous les achats | - |
| `GET` | `/api/achats/{id}` | Achat par ID | - |
| `GET` | `/api/achats/product/{id}` | Achats par produit | - |
| `POST` | `/api/achats` | Créer un achat (stock ⬆️) | ✅ JSON |
| `PUT` | `/api/achats/{id}` | Modifier un achat | ✅ JSON |
| `DELETE` | `/api/achats/{id}` | Supprimer un achat (stock ⬇️) | - |

### Ventes

| Méthode | URL | Description | Body |
|---|---|---|---|
| `GET` | `/api/ventes` | Liste toutes les ventes | - |
| `GET` | `/api/ventes/{id}` | Vente par ID | - |
| `GET` | `/api/ventes/product/{id}` | Ventes par produit | - |
| `POST` | `/api/ventes` | Créer une vente (stock ⬇️) | ✅ JSON |
| `PUT` | `/api/ventes/{id}` | Modifier une vente | ✅ JSON |
| `DELETE` | `/api/ventes/{id}` | Supprimer une vente (stock ⬆️) | - |

---

## 📝 Exemples de requêtes

### Créer un produit

```bash
curl -X POST http://localhost:8080/api/produits \
  -H "Content-Type: application/json" \
  -d '{
    "ref": "PRD-001",
    "name": "iPhone 15 Pro Max",
    "stock": 50
  }'
```

**Réponse (201 Created) :**

```json
{
    "id": 1,
    "ref": "PRD-001",
    "name": "iPhone 15 Pro Max",
    "stock": 50.0,
    "createdAt": "2024-03-15T10:30:00",
    "updatedAt": "2024-03-15T10:30:00"
}
```

### Créer un achat (stock ⬆️)

```bash
curl -X POST http://localhost:8080/api/achats \
  -H "Content-Type: application/json" \
  -d '{
    "dateP": "2024-01-15T10:00:00.000+00:00",
    "quantity": 30,
    "productId": 1
  }'
```

**Réponse (201 Created) :**

```json
{
    "id": 1,
    "dateP": "2024-01-15T10:00:00.000+00:00",
    "quantity": 30.0,
    "productId": 1,
    "productName": "iPhone 15 Pro Max",
    "productRef": "PRD-001"
}
```

> 📈 Stock iPhone : 50 → **80** (+30)

### Créer une vente (stock ⬇️)

```bash
curl -X POST http://localhost:8080/api/ventes \
  -H "Content-Type: application/json" \
  -d '{
    "dateP": "2024-01-20T14:00:00.000+00:00",
    "quantity": 5,
    "productId": 1
  }'
```

**Réponse (201 Created) :**

```json
{
    "id": 1,
    "dateP": "2024-01-20T14:00:00.000+00:00",
    "quantity": 5.0,
    "productId": 1,
    "productName": "iPhone 15 Pro Max",
    "productRef": "PRD-001",
    "productStock": 75.0
}
```

> 📉 Stock iPhone : 80 → **75** (-5)

### Erreur : Stock insuffisant

```bash
curl -X POST http://localhost:8080/api/ventes \
  -H "Content-Type: application/json" \
  -d '{
    "dateP": "2024-01-25T10:00:00.000+00:00",
    "quantity": 999,
    "productId": 1
  }'
```

**Réponse (400 Bad Request) :**

```json
{
    "timestamp": "2024-03-15T14:30:00",
    "status": 400,
    "error": "Bad Request",
    "message": "Stock insuffisant pour 'iPhone 15 Pro Max'. Disponible: 75.00, Demandé: 999.00"
}
```

### Erreur : Validation

```bash
curl -X POST http://localhost:8080/api/produits \
  -H "Content-Type: application/json" \
  -d '{
    "ref": "",
    "name": "",
    "stock": -10
  }'
```

**Réponse (400 Bad Request) :**

```json
{
    "timestamp": "2024-03-15T14:30:00",
    "status": 400,
    "error": "Erreurs de validation",
    "details": {
        "ref": "La référence est obligatoire",
        "name": "Le nom est obligatoire",
        "stock": "Le stock ne peut pas être négatif"
    }
}
```

---

## 🧪 Tests unitaires

### Lancer les tests

```bash
mvn test
```

### Résultat attendu

```
Tests ProduitsService
  ✅ findAll - Doit retourner la liste des produits
  ✅ findById - Doit retourner le produit quand il existe
  ✅ findById - Doit lancer exception quand produit n'existe pas
  ✅ create - Doit créer un produit avec succès
  ✅ create - Doit échouer si référence existe déjà
  ✅ update - Doit mettre à jour le produit
  ✅ delete - Doit supprimer le produit
  ✅ delete - Doit échouer si produit n'existe pas

Tests AchatsService
  ✅ create - Doit créer un achat et augmenter le stock
  ✅ create - Doit échouer si produit n'existe pas
  ✅ delete - Doit supprimer et diminuer le stock

Tests VentesService
  ✅ create - Doit créer une vente et diminuer le stock
  ✅ create - Doit échouer si stock insuffisant
  ✅ create - Doit échouer si produit n'existe pas
  ✅ delete - Doit supprimer et augmenter le stock
  ✅ create - Doit créer une vente avec exactement le stock disponible

Tests run: 16, Failures: 0, Errors: 0
BUILD SUCCESS ✅
```

### Ce que les tests vérifient

| Test | Vérifie que... |
|---|---|
| `findAll` | La liste des produits est retournée correctement |
| `findById` (existe) | Un produit existant est trouvé |
| `findById` (n'existe pas) | Une exception est levée |
| `create` (succès) | Le produit est créé et sauvegardé |
| `create` (doublon ref) | Une référence dupliquée est rejetée |
| `update` | Le produit est mis à jour |
| `delete` | Le produit est supprimé |
| `achat.create` | Le stock **augmente** après un achat |
| `achat.delete` | Le stock **diminue** après suppression d'un achat |
| `vente.create` | Le stock **diminue** après une vente |
| `vente.create` (stock insuffisant) | L'exception **InsufficientStockException** est levée |
| `vente.delete` | Le stock **augmente** après suppression d'une vente |

---

## 📸 Captures d'écran

### Structure du projet
![Structure](screenshots/01-project-structure.png)

### Tests unitaires réussis
![Tests](screenshots/02-tests-results.png)

### POST - Créer un produit
![Create Product](screenshots/03-create-product.png)

### GET - Liste des produits
![List Products](screenshots/04-list-products.png)

### POST - Créer un achat (stock ⬆️)
![Create Achat](screenshots/05-create-achat.png)

### GET - Liste des achats
![List Achats](screenshots/06-list-achats.png)

### POST - Créer une vente (stock ⬇️)
![Create Vente](screenshots/07-create-vente.png)

### GET - Liste des ventes
![List Ventes](screenshots/08-list-ventes.png)

### Erreur - Stock insuffisant
![Error Stock](screenshots/09-error-stock.png)

### DELETE - Stock rétabli
![Delete Restore](screenshots/10-delete-restore.png)

### Docker Desktop
![Docker](screenshots/11-docker-desktop.png)

### Logs Spring Boot
![Logs](screenshots/12-spring-logs.png)

---

## 📂 Structure des packages

```
src/main/java/com/groupeisi/company/
│
├── CommerceEnLigneApplication.java    → Classe principale Spring Boot
│
├── entities/                          → Entités JPA (mapping BDD)
│   ├── Produits.java                  → Table produits
│   ├── Achats.java                    → Table achats
│   └── Ventes.java                    → Table ventes
│
├── dto/                               → Data Transfer Objects
│   ├── ProduitsDTO.java               → + validation @NotBlank, @Min
│   ├── AchatsDTO.java                 → + validation @NotNull
│   └── VentesDTO.java                 → + validation @NotNull
│
├── mapper/                            → Convertisseurs Entity ↔ DTO
│   ├── ProduitsMapper.java            → @Component (injection Spring)
│   ├── AchatsMapper.java
│   └── VentesMapper.java
│
├── dao/                               → Repositories (accès BDD)
│   ├── ProduitsRepository.java        → extends JpaRepository
│   ├── AchatsRepository.java          → + findByProductId
│   └── VentesRepository.java          → + findByProductId
│
├── service/                           → Logique métier
│   ├── ProduitsService.java           → CRUD + validation ref unique
│   ├── AchatsService.java             → CRUD + stock augmente
│   └── VentesService.java             → CRUD + stock diminue + vérification
│
├── controller/                        → API REST
│   ├── ProduitsController.java        → /api/produits
│   ├── AchatsController.java          → /api/achats
│   └── VentesController.java          → /api/ventes
│
└── exception/                         → Gestion des erreurs
    ├── ResourceNotFoundException.java → 404 Not Found
    ├── InsufficientStockException.java → 400 Bad Request
    └── GlobalExceptionHandler.java    → @RestControllerAdvice

src/test/java/com/groupeisi/company/
└── service/
    ├── ProduitsServiceTest.java       → 8 tests
    ├── AchatsServiceTest.java         → 3 tests
    └── VentesServiceTest.java         → 5 tests
```

---

## ⚙️ Configuration Docker

### Services

| Service | Image | Port interne | Port externe |
|---|---|---|---|
| **app** | Spring Boot + JDK 17 | 8080 | 8080 |
| **mysql** | MySQL 8.0 | 3306 | 3307 |

### Variables d'environnement

| Variable | Valeur |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://mysql:3306/commerce_db` |
| `SPRING_DATASOURCE_USERNAME` | `commerce_user` |
| `SPRING_DATASOURCE_PASSWORD` | `commerce_pass` |

### Commandes Docker

```bash
docker-compose up --build -d    # Démarrer
docker-compose logs -f app      # Voir les logs
docker-compose ps               # État des conteneurs
docker-compose down             # Arrêter
```

---

## 👨‍💻 Auteur

| |                                |
|---|--------------------------------|
| **Nom** | Aboulma-ali Abdoulaye          |
| **Email** | aboulma-aliisidk@groupeisi.com |
| **Formation** | Groupe ISI                     |
| **Année** | 2025-2026                      |
| **Module** | Spring Boot                    |
| **Professeur** | Ngor SECK                      |

---

## 📝 Master 1 en Informatique - Spécialité Génie Logiciel (GL)

Ce projet est réalisé dans le cadre d'un exercice académique au **Groupe ISI**.