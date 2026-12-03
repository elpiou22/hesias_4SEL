# Moment Jeux

Moment jeux est l'application qui servira pour la rédaction des tests Selenium durant cette semaine.

Site communautaire autour des jeux vidéo : les joueurs consultent un catalogue de jeux et publient des avis, les modérateurs ajoutent des jeux et valident les avis.

Stack : Java 25, Spring Boot 4 (Spring MVC, Spring Data JPA, Spring Security), vues en JSP, base MariaDB.

## Fonctionnalités

- inscription et connexion (toutes les pages demandent d'être connecté, sauf login et inscription)
- liste des jeux avec recherche, filtres, tri et pagination
- fiche d'un jeu et publication d'un avis (note + commentaire)
- page profil d'un joueur avec ses avis
- côté modérateur : ajout d'un jeu, upload de son image, modération des avis, export Excel des avis

## Entités

Les utilisateurs sont stockés dans une seule table `user`, la colonne `type` fait la différence entre les deux rôles :

- **User** (abstraite) : pseudo, email, mot de passe, uuid
  - **Gamer** : date de naissance, écrit des avis
  - **Moderator** : numéro de téléphone, ajoute des jeux et modère les avis

- **Game** : nom, description, date de sortie, image. Un jeu a un genre, une classification, un modèle économique, un éditeur et le modérateur qui l'a ajouté. Il est disponible sur une ou plusieurs plateformes
- **Review** : note, commentaire, date de création. Un avis est écrit par un Gamer sur un Game. Tant que `moderatedAt` est vide, il n'est pas encore validé

Tables de référence (un nom + un slug) :

- **Genre** : RPG, FPS, etc.
- **Platform** : PC, PS5, Switch… (relation many-to-many avec Game)
- **Publisher** : l'éditeur
- **Classification** : la classification PEGI
- **BusinessModel** : Free-to-Play, Pay-to-Play…

```
Gamer 1 ── n Review n ── 1 Game n ── n Platform
                            │
                            ├── n..1 Genre
                            ├── n..1 Classification
                            ├── n..1 BusinessModel
                            ├── n..1 Publisher
                            └── n..1 Moderator
```

## Lancer le projet

Prérequis : Java 25, Docker et `make`

1. Démarrer la base :

   ```bash
   make start
   ```

   Ça lance MariaDB (port 3306) et phpMyAdmin (http://localhost:8080). Au premier démarrage, le fichier `db_moment-jeux.sql` est importé automatiquement

2. Lancer l'application :

   ```bash
   ./mvnw spring-boot:run
   ```

   Elle est accessible sur http://localhost:8081

3. Avec la migration des tests lancés via SpringBoot (profil de test), il faut lancer les tests via la commande maven (compatibilité entre windows et wsl)

```bash
./mvnw test 
```



### Comptes de test

Tous les comptes du jeu de données ont le même mot de passe : `123`.

Voici deux comptes :

| Rôle       | Pseudo        |
|------------|---------------|
| Modérateur | `admin`       |
| Joueur     | `jacklynhyde` |

### Commandes utiles

| Commande       | Rôle                                                  |
|----------------|-------------------------------------------------------|
| `make up`      | démarre les conteneurs                                |
| `make down`    | arrête et supprime les conteneurs                     |
| `make logs`    | affiche les logs                                      |
| `make db`      | réimporte le dump SQL dans la base existante          |
| `make reset`   | supprime les données et repart d'une base propre      |

### Selenium Grid

```bash
make grid-up
make db-test              # réinitialise la base de test
make grid-login           # LoginTest, sans parallélisme
make grid-test GRID_THREADS=4
make grid-test BROWSER=firefox GRID_THREADS=4
make grid-test BROWSER=edge GRID_THREADS=2
make grid-test BROWSER=opera GRID_THREADS=2
make grid-test BROWSER=brave GRID_THREADS=2
make grid-down
```

La console est disponible sur http://localhost:4444. La Grid utilise quatre
sessions Chrome et deux sessions Firefox par défaut ; pour expérimenter avec
deux places Chrome, démarrer avec `GRID_CHROME_SESSIONS=2 make grid-up`.
Le navigateur par défaut est Chrome ; `BROWSER` permet aussi de sélectionner
`firefox`, `edge`, `opera` ou `brave`. La première commande `make grid-up`
construit les images personnalisées Opera et Brave, ce qui prend plus de temps
et télécharge leurs paquets. Ces deux images sont prévues pour Linux amd64 ;
elles installent ChromeDriver selon la version Chromium du navigateur.
Les numéros de version renvoyés par WebDriver pour Opera et Brave correspondent
à leur moteur Chromium. Pour ces deux navigateurs, les tests utilisent la Grid.
Les commandes de test configurent
`GRID_URL`, `BASE_URL` et IPv4 pour Docker Desktop avec WSL. Sans `GRID_URL`,
Chrome, Firefox et Edge utilisent le navigateur local, qui doit être installé.
Le rapport Allure indique le navigateur, sa version et l'adresse de la Grid.
Pour obtenir un rapport correspondant à une seule exécution, effacer les anciens
résultats générés avant de relancer les tests avec `./mvnw clean`.

Mesures relevées le 3 décembre, avec la suite actuelle de 11 tests (durée
totale Maven, démarrage de Spring et éventuelle compilation compris) :

| Mode | Threads | Places Chrome | Durée |
|------|---------|---------------|-------|
| Grid | 1 | 2 | 1 min 05 s |
| Grid | 4 | 2 | 1 min 39 s |
| Grid | 4 | 4 | 1 min 29 s |

Avec deux places pour quatre demandes, deux sessions occupent la Grid et les
autres attendent dans la file. Ces mesures individuelles incluent le coût de
démarrage et ne suffisent pas à comparer précisément les performances.

Le workflow GitHub Actions exécute aussi les tests sur la Grid avec une matrice
Chrome/Firefox/Edge/Opera/Brave. Chaque job Grid fournit un artefact `allure-results-grid-<navigateur>` ;
seul le job sans Grid publie sur GitHub Pages.

Durées CI à relever après le prochain lancement dans l'onglet Actions :

| Job | Durée |
|-----|-------|
| Sans Grid | À relever |
| Grid Chrome | À relever |
| Grid Firefox | À relever |
| Grid Edge | À relever |
| Grid Opera | À relever |
| Grid Brave | À relever |

La durée totale inclut l'installation, le démarrage des conteneurs et des
tests : le parallélisme ne garantit donc pas à lui seul un job plus rapide.
