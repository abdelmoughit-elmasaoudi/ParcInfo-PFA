# ParcInfo — Gestion du Parc Informatique

Application web de gestion du parc informatique et des affectations matérielles.  
**Backend :** Java Spring Boot 3 · **Frontend :** HTML/CSS/JavaScript · **BDD :** MySQL (XAMPP)

---

## 🚀 Installation complète (XAMPP + Maven)

### Prérequis

| Outil | Version minimale | Téléchargement |
|-------|-----------------|----------------|
| Java JDK | 17 | https://adoptium.net |
| Maven | 3.8 | https://maven.apache.org |
| XAMPP | 8.x | https://www.apachefriends.org |

---

### Étape 1 — Lancer XAMPP et créer la base de données

1. Ouvrir **XAMPP Control Panel**
2. Démarrer **Apache** et **MySQL**
3. Ouvrir **phpMyAdmin** → `http://localhost/phpmyadmin`
4. Cliquer sur **"Importer"** (menu du haut)
5. Choisir le fichier : `create_database.sql`
6. Cliquer **"Exécuter"**

> ✅ La base `parc_informatique` est créée avec 17 équipements et 8 utilisateurs de démonstration.

---

### Étape 2 — Vérifier la configuration

Ouvrir `src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/parc_informatique?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=          ← laisser vide si XAMPP sans mot de passe root
```

> **Note :** Si votre MySQL XAMPP a un mot de passe root, ajoutez-le ici.

---

### Étape 3 — Démarrer le backend

Ouvrir un terminal dans le dossier du projet :

```bash
mvn spring-boot:run
```

Au premier démarrage, `DataInitializer` :
1. Crée les rôles si absents
2. Détecte et corrige automatiquement les hachages de mots de passe invalides
3. Affiche dans les logs : `✅ Password integrity check complete`

> **Le serveur écoute sur :** `http://localhost:8080/api`

---

### Étape 4 — Ouvrir l'interface

Ouvrir le fichier `parc-informatique.html` dans Chrome/Firefox.

### 🔑 Identifiants de démonstration

| Rôle | Email | Mot de passe |
|------|-------|-------------|
| **Administrateur** | admin@parc.local | **Admin@1234** |
| Gestionnaire | karim.benali@parc.local | Admin@1234 |
| Technicien | youssef.alami@parc.local | Admin@1234 |
| Bénéficiaire | fatima.idrissi@parc.local | Admin@1234 |

> Tous les mots de passe sont automatiquement synchronisés au démarrage.

---

## 🗂 Structure du projet

```
parc-informatique-backend/
├── parc-informatique.html          ← Interface web (ouvrir dans un navigateur)
├── create_database.sql             ← Script de création de la BD + données démo
├── ParcInfo_Postman_Collection.json← Collection de tests API Postman
├── pom.xml                         ← Dépendances Maven
├── README.md
└── src/main/java/com/parc/informatique/
    ├── config/
    │   ├── DataInitializer.java    ← Initialisation BD + correction des mots de passe
    │   └── SecurityConfig.java    ← JWT + CORS + contrôle d'accès par rôle
    ├── controller/                 ← Endpoints REST (Auth, Equipment, Assignment…)
    ├── service/                    ← Logique métier + journalisation
    ├── repository/                 ← Spring Data JPA
    ├── model/                      ← Entités JPA
    ├── dto/                        ← Objets Request/Response
    ├── security/                   ← JWT filter, UserDetailsService
    └── exception/                  ← GlobalExceptionHandler
```

---

## 📡 API REST — Référence rapide

Base URL : `http://localhost:8080/api`  
Toutes les routes (sauf `/auth/login`) nécessitent : `Authorization: Bearer <token>`

| Module | Méthode | Endpoint | Description |
|--------|---------|----------|-------------|
| Auth | POST | `/auth/login` | Connexion → JWT |
| Équipements | GET | `/equipments?status=&categoryId=&q=` | Liste / recherche |
| Équipements | POST/PUT/DELETE | `/equipments/{id}` | CRUD |
| Affectations | POST | `/assignments` | Affecter un équipement |
| Affectations | POST | `/assignments/{id}/return` | Restituer |
| Maintenances | GET/POST | `/maintenances` | Liste / créer |
| Maintenances | PUT | `/maintenances/{id}` | Mettre à jour / clôturer |
| Utilisateurs | GET/POST/PUT | `/users` | Gestion des comptes |
| Tableau de bord | GET | `/dashboard/stats` | KPIs agrégés |
| Historique | GET | `/history?limit=100` | Journal des opérations |
| Référentiels | GET/POST/PUT/DELETE | `/categories`, `/suppliers`, `/services`, `/rooms` | Données de référence |

---

## 🔄 Cycle de vie d'un équipement

```
AVAILABLE ──affecter──► ASSIGNED
AVAILABLE ──maintenance──► MAINTENANCE
ASSIGNED  ──restituer──► AVAILABLE
MAINTENANCE ──résolu──► AVAILABLE
MAINTENANCE ──irréparable──► OUT_OF_SERVICE
```

---

## 🐙 Mettre le projet sur GitHub

### 1 — Créer un compte et un dépôt

1. Aller sur [github.com](https://github.com) → **Sign up** (si pas de compte)
2. Cliquer **"New repository"** (bouton vert)
3. Nom : `parc-informatique` (ou `PFA-ParcInfo`)
4. Visibilité : **Private** (pour un PFA) ou Public
5. **NE PAS** cocher "Add README" (on en a déjà un)
6. Cliquer **"Create repository"**

### 2 — Configurer Git localement

Ouvrir un terminal PowerShell dans le dossier du projet :

```powershell
# 1. Configurer votre identité Git (une seule fois)
git config --global user.name  "Votre Nom"
git config --global user.email "votre@email.com"

# 2. Initialiser le dépôt
cd "C:\Users\G\Desktop\EMSI\PFA\ParcInfo_FULL\parc-informatique-backend"
git init

# 3. Créer le .gitignore
# (voir section suivante)

# 4. Ajouter tous les fichiers
git add .

# 5. Premier commit
git commit -m "Initial commit — ParcInfo PFA"

# 6. Lier au dépôt GitHub (remplacer par votre URL)
git remote add origin https://github.com/VOTRE_USER/parc-informatique.git

# 7. Pousser
git branch -M main
git push -u origin main
```

### 3 — Fichier `.gitignore` (obligatoire)

Créer le fichier `.gitignore` à la racine du projet :

```
# Maven
target/
*.class
*.jar

# IDE
.idea/
*.iml
.vscode/
*.suo

# OS
.DS_Store
Thumbs.db

# Logs
*.log

# Ne pas versionner les credentials locaux
# (le prof modifiera application.properties de son côté)
```

### 4 — Mises à jour futures

```powershell
# Après chaque modification importante
git add .
git commit -m "Description de la modification"
git push
```

---

## ✅ Checklist démo pour la soutenance

- [ ] XAMPP démarré (Apache + MySQL)
- [ ] `create_database.sql` importé dans phpMyAdmin
- [ ] `mvn spring-boot:run` lancé → logs montrent `✅ Password integrity check complete`
- [ ] `parc-informatique.html` ouvert dans Chrome
- [ ] Login : `admin@parc.local` / `Admin@1234`
- [ ] Démonstration : Dashboard → Équipements (17) → Affectation → Maintenance → Restitution → Historique

---

*Projet de Fin d'Année — EMSI · Java Spring Boot + HTML/CSS/JS + MySQL*
