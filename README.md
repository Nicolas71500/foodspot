# FoodSpot (MVP)

API **Java 21 / Spring Boot** (`backend`) et application **Angular 22** (`frontend`).

## Installation

### 1. Prérequis

| Outil | Version |
| --- | --- |
| Java (JDK) | 21 ou plus |
| Maven | 3.6.3 ou plus |
| Node.js (avec npm) | 22.22.3+, 24.15+ ou 26+ |

**macOS** (avec [Homebrew](https://brew.sh)) :

    brew install openjdk@21 maven node

Homebrew n'ajoute pas ce Java au système. Ajouter à `~/.zshrc`, puis rouvrir le Terminal :

    export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"

**Windows** :

    winget install EclipseAdoptium.Temurin.21.JDK
    winget install OpenJS.NodeJS.LTS

Maven se télécharge sur https://maven.apache.org/download.cgi (ajouter son dossier `bin` au PATH).

Vérifier : `java -version`, `mvn -v`, `node -v`.

### 2. Lancer

**macOS, en une commande**, depuis le dossier du projet :

    bash lancer.command

**Partout, avec deux terminaux** :

    cd backend
    mvn spring-boot:run

puis

    cd frontend
    npm install
    npm start

Ouvrir http://localhost:4200. L'API répond sur http://localhost:8080/api/machines.
Arrêter avec Ctrl + C.

### 3. Tests de l'API

    cd backend
    mvn test

### En cas de problème

- **« Unable to locate a Java Runtime »** : `JAVA_HOME` n'est pas défini (voir les prérequis).
- **Port 8080 ou 4200 déjà utilisé** : arrêter l'ancienne instance.
- **Fond de carte gris** : vérifier la connexion Internet.

## Contenu

- Connexion simulée, ou « Continuer sans compte »
- Carte et liste des 7 distributeurs
- Filtres : type de plat, prix maximum, paiement, distance (US1 à US5)
- Fiche : menu, prix, stock, paiements
- Signalement d'un problème
- Onglet « Fidélité » : une carte par distributeur, 9e repas offert (tampons fictifs, non modifiables)
- « J'y vais » : itinéraire Google Maps
- Thème clair ou sombre, mémorisé par le navigateur

## Limites

- Menus, prix, stocks, paiements et coordonnées GPS sont fictifs ou approximatifs.
- Pas de base de données : les signalements sont perdus à l'arrêt du serveur.
- « Espèces » a été ajouté à Port du Canal et Clemenceau pour que le filtre de paiement serve à quelque chose.
- La position par défaut est fixe (près de la place Darcy) ; « Utiliser ma position » prend la vraie.
- Les distances sont à vol d'oiseau.
- Pas encore : comptes réels, ajout de tampons après un achat.
- Le fond de carte (OpenStreetMap) demande une connexion Internet.
