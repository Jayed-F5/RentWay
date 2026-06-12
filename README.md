# 🚗 RentWay — Système de Location de Voitures

Application de gestion de location de voitures développée en Java/JavaFX.

---

## 📋 Fonctionnalités

### 👨‍💼 Admin
- Tableau de bord avec statistiques en temps réel
- Gestion des voitures (ajout, modification, suppression)
- Gestion des réservations (confirmation, annulation, termination)
- Gestion des clients

### 👤 Client
- Consultation des voitures disponibles
- Réservation en ligne
- Suivi des réservations
- Gestion du profil

---

## 🛠️ Technologies

- Java 17
- JavaFX 21
- MySQL 8
- Maven 3.8
- BCrypt (hashage des mots de passe)

---

## ✅ Prérequis

- [JDK 17+](https://www.oracle.com/java/technologies/downloads/)
- [MySQL 8+](https://dev.mysql.com/downloads/)
- [Maven 3.8+](https://maven.apache.org/download.cgi)

---

## ⚙️ Installation

### 1. Cloner le projet
```bash
git clone https://github.com/ayedjayed/RentWay.git
cd RentWay
```

### 2. Créer la base de données
- Ouvrir **MySQL Workbench**
- Exécuter le fichier `database_setup.sql`

### 3. Configurer la connexion
Modifier le fichier `src/main/resources/config.properties` :
```
db.url=jdbc:mysql://localhost:3306/location_voitures
db.username=root
db.password=VOTRE_MOT_DE_PASSE
```

### 4. Lancer l'application
```bash
mvn javafx:run
```

---

## 👤 Compte Admin par défaut

| Champ | Valeur |
|-------|--------|
| Email | admin1@location.ma |
| Mot de passe | password |

---

## 🗄️ Structure du projet

```
RentWay/
├── src/
│   ├── main/
│   │   ├── java/com/locationvoitures/
│   │   │   ├── controller/      # Contrôleurs admin et client
│   │   │   ├── dao/             # Accès base de données
│   │   │   ├── model/           # Modèles (Car, User, Reservation...)
│   │   │   ├── service/         # Logique métier
│   │   │   └── util/            # Utilitaires (SceneRouter, SessionManager...)
│   │   └── resources/
│   │       ├── css/             # Styles
│   │       ├── fxml/            # Interfaces (admin, auth, client)
│   │       └── images/          # Icônes
├── database_setup.sql            # Script SQL
└── pom.xml                       # Configuration Maven
```

---

## 📸 Screenshots
![LOGIN] <img width="1919" height="1079" alt="image" src="https://github.com/user-attachments/assets/819dffd6-69f9-419f-8ca1-bdab92dd42e9" />
![DASHBOARD ADMIN] <img width="1919" height="1073" alt="image" src="https://github.com/user-attachments/assets/52fe5e27-625f-43d6-87fa-75fcfc8dad86" />
![Voitures] <img width="1919" height="1079" alt="image" src="https://github.com/user-attachments/assets/dc39da3e-a1f3-44c2-ae5a-4b00d31fb3d6" />
![DASHBOARD CLIENT] <img width="1919" height="1079" alt="image" src="https://github.com/user-attachments/assets/a61ef5e6-def7-446d-9f91-9cf8e0ce86be" />




---

## 👨‍💻 Développé par

**Mohamed El Amine Jayed**
