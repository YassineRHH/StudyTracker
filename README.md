# 📚 StudyTracker — Assistant Mobile de Suivi & Révision

![Platform](https://img.shields.io/badge/Plateforme-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Langage-Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![UI](https://img.shields.io/badge/Design-Material%20Design%203-4F46E5?style=flat-square&logo=materialdesign&logoColor=white)

**StudyTracker** est une application mobile native Android développée en **Java** qui accompagne les étudiants dans l'organisation de leurs cours, la priorisation de leurs révisions avant les examens et la mesure de leur temps d'étude.

---

## 🎯 Objectif du Projet

Pendant la période d'examens, les étudiants jonglent souvent entre plusieurs supports dispersés (notes, calendriers, listes de chapitres, chronomètres). **StudyTracker** réunit tout le cycle de révision dans une seule interface claire et sans distraction :

1. **Centraliser** toutes ses matières, coefficients, dates d'examens et contacts enseignants.
2. **Visualiser** en temps réel son avancement chapitre par chapitre et le compte à rebours avant chaque épreuve (`J - X`).
3. **Prioriser** intelligemment les matières urgentes grâce à l'espace **« À revoir »**.
4. **Pratiquer** efficacement avec un **Minuteur Pomodoro (25 min)** relié directement aux **statistiques d'étude**.

---

## ✨ Fonctionnalités Principales

### 1. 🏠 Tableau de bord (Accueil)
- Accueil personnalisé affichant la liste complète des matières suivies.
- Cartes synthétiques indiquant le **nom du cours**, le **badge de jours restants** avant l'examen et une **barre de progression** dynamique.
- État vide illustré guidant l'utilisateur lors du premier lancement.
- Accès rapide vers **À revoir**, **Statistiques** et l'ajout d'une nouvelle matière.

### 2. ➕ Ajout & Modification de Matière
- Formulaire guidé avec champs Material Design 3 :
  - **Nom de la matière**
  - **Nom et adresse e-mail de l'enseignant**
  - **Coefficient**
  - **Date de l'examen** (via sélecteur de calendrier interactif)

### 3. 📖 Détail d'une Matière & Suivi des Chapitres
- Récapitulatif complet de la matière et jauge d'avancement calculée automatiquement.
- **Gestion des chapitres :** ajout rapide de nouveaux chapitres et cases à cocher pour valider les chapitres terminés.
- **Actions rapides & Intents implicites Android :**
  - Modification ou suppression de la matière
  - **Partage** du suivi de révision vers d'autres applications
  - **Envoi d'e-mail direct à l'enseignant** en un clic

### 4. 📌 Espace « À revoir » (Priorisation)
- Mise en avant ordonnée des matières nécessitant une révision prioritaire (en fonction de l'échéance de l'examen, du coefficient et de la progression).
- Sélection directe d'une matière prioritaire pour lancer immédiatement une session de travail chronométrée.

### 5. ⏱ Minuteur Pomodoro (Focus 25:00)
- Sélection de la matière étudiée pour la session en cours.
- Cadran circulaire de concentration **25 minutes** avec barre de progression visuelle et contrôles **Démarrer / Arrêter**.
- Comptabilisation automatique du temps consacré à la matière choisie.

### 6. 📊 Statistiques & Régularité
- **Temps total étudié** cumulé sur l'ensemble des matières.
- **Progression globale** moyenne sur tout le programme.
- **Série d'étude (*Streak*)** pour encourager la régularité quotidienne.
- Détail de la répartition des **heures étudiées par matière**.

---

## 🗺️ Architecture & Navigation

Le projet suit une organisation structurée **MVC (`model` / `controller` / `res/layout`)** autour de 6 activités principales :

```text
app/src/main/
├── java/com/example/studytracker/
│   ├── model/              # Modèles de données (Matières, Chapitres, Persistance)
│   └── controller/
│       ├── MainActivity.java      # Écran d'accueil & liste des matières
│       ├── AjoutMatiere.java      # Formulaire de création / modification
│       ├── DetailMatiere.java     # Gestion des chapitres, partage & mail enseignant
│       ├── ARevoir.java           # Liste des matières prioritaires
│       ├── Minuteur.java          # Session Pomodoro 25 min
│       └── Statistiques.java      # Indicateurs globaux & heures par matière
│
├── res/
│   ├── layout/             # Interfaces XML Material Design 3
│   ├── drawable/           # Formes arrondies, badges, icônes vectorielles
│   └── values/             # Palette de couleurs, chaînes (@string) et thèmes
│
└── AndroidManifest.xml
```

### Flux de navigation :
```text
                  ┌──► AjoutMatiere (Créer / Modifier)
                  │
MainActivity ─────┼──► DetailMatiere (Chapitres ☑ / Partager / Mail)
  (Accueil)       │
                  ├──► ARevoir (Priorités) ──► Minuteur (25:00) ──┐
                  │                                               ▼
                  └──────────────────────────────────────► Statistiques
```

---

## 🛠️ Technologies & Composants Utilisés

- **Langage :** Java (SDK Android)
- **Interface Utilisateur :** XML + **Material Design 3** (`MaterialCardView`, `TextInputLayout`, `MaterialButton`, `ExtendedFloatingActionButton`)
- **Composants Android :**
  - `Activities` & `Intents` explicites (navigation + passage de données)
  - `Intents` implicites (`ACTION_SEND`, `ACTION_SENDTO` pour le partage et l'e-mail enseignant)
  - `ListView` & `Adapters` personnalisés (`CheckedTextView`, cartes de matières, chapitres)
  - `DatePickerDialog` pour la sélection de la date d'examen
  - `CountDownTimer` pour le minuteur Pomodoro

---

## 🚀 Installation & Exécution

1. **Cloner le dépôt** (ou ouvrir le dossier du projet) :
   ```bash
   git clone https://github.com/votre-utilisateur/StudyTracker.git
   ```
2. Ouvrir **Android Studio** et sélectionner **Open** → choisir le dossier `StudyTracker`.
3. Laisser **Gradle** synchroniser les dépendances automatiquement (`Sync Now`).
4. Lancer l'application (**Run ▶**) sur un émulateur Android ou un appareil physique (Android 8.0 / API 26 ou supérieur recommandé).

---

## 👤 Auteur

Projet réalisé dans le cadre du **TP Développement Mobile Android**.
