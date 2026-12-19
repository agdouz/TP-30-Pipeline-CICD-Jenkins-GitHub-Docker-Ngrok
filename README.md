# TP 30 : Pipeline CI/CD avec Jenkins, GitHub, Docker et ngrok

**Auteur :** Mouad Agdouz  
**GitHub :** [https://github.com/agdouz](https://github.com/agdouz)  
**Cours :** Architecture Microservices : Conception, Déploiement et Orchestration (Cours 7)  
**Lab :** TP 30 (Lab ID: 273)

---

## 📌 Objectif du Projet

Ce projet met en place un pipeline **CI/CD** complet pour une application **Spring Boot (`Point-of-sale`)** :
1. Récupération automatique du code depuis **GitHub**
2. Compilation et exécution des tests unitaires via **Maven** (`mvn clean install`)
3. Construction de l'image **Docker** (`agdouz/pos`)
4. Lancement du conteneur **Docker** (`test-pos`, mapping de port `8585:8282`)
5. Déclenchement automatique à chaque `git push` grâce à un **Webhook GitHub** exposé par **ngrok**

---

## 🏗️ Architecture du Pipeline CI/CD

```mermaid
flowchart LR
    Dev["Développeur (git push)"] --> GH["GitHub Repository (main)"]
    GH -->|"Webhook POST /github-webhook/"| Ngrok["ngrok (HTTPS public tunnel)"]
    Ngrok --> Jenkins["Jenkins (localhost:8080)"]
    Jenkins --> S1["1. Git Clone"]
    S1 --> S2["2. Build (Maven 3.9.6)"]
    S2 --> S3["3. Create Docker Image (agdouz/pos)"]
    S3 --> S4["4. Run (test-pos, 8585:8282)"]
```

---

## 📂 Structure du Dépôt

```text
TP30-Pipeline-CICD-Jenkins-GitHub-Docker-Ngrok/
├── Jenkinsfile                  # Pipeline déclaratif Jenkins (Parties D & E)
├── Dockerfile                   # Build multi-stage Docker depuis la racine
├── docker-compose.yml           # Orchestration locale du conteneur test-pos
├── .gitignore                   # Exclusion des artefacts build, IDE et secrets
├── README.md                    # Documentation complète du TP
└── POV-JAVA/                    # Application Spring Boot (Point-of-sale)
    ├── pom.xml                  # Configuration Maven (Spring Boot 3.4.3, Java 17)
    ├── Dockerfile               # Image Docker runtime (eclipse-temurin:17-jre)
    ├── .gitignore
    └── src/
        ├── main/java/com/example/Point/of/sale/
        │   ├── PointOfSaleApplication.java
        │   └── controller/HelloController.java
        ├── main/resources/application.properties
        └── test/java/com/example/Point/of/sale/
            └── PointOfSaleApplicationTests.java
```

---

## 🌐 Endpoints REST

| Méthode | Chemin | Local (`:8282`) | Docker (`:8585`) | Réponse |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/` | `http://localhost:8282/` | `http://localhost:8585/` | `Hello from New Test :)` *(après Tâche 17)* |
| `GET` | `/user` | `http://localhost:8282/user` | `http://localhost:8585/user` | `Users` |
| `GET` | `/presentation` | `http://localhost:8282/presentation` | `http://localhost:8585/presentation` | `presentation` |
| `GET` | `/actuator/health` | `http://localhost:8282/actuator/health` | `http://localhost:8585/actuator/health` | `{"status":"UP"}` |

---

## 🚀 Guide de Mise en Œuvre (Parties A à F)

### Partie A — Installation et première connexion à Jenkins (Tâches 1 & 2)
1. Télécharger et installer la version stable Windows de **Jenkins** depuis [jenkins.io](https://www.jenkins.io/download/).
2. Accéder à `http://localhost:8080`.
3. Terminer la configuration initiale (mot de passe admin initial, installation des plugins recommandés) jusqu'au **Dashboard**.

### Partie B — Configuration de Maven dans Jenkins (Tâches 3 & 4)
1. Aller dans **Manage Jenkins** → **Tools**.
2. Dans **Maven installations**, cliquer sur **Add Maven**.
3. Renseigner le nom exact : `maven` (identique à `tools { maven 'maven' }` dans le `Jenkinsfile`).
4. Cocher **Install automatically**, sélectionner la version **3.9.6**, puis cliquer sur **Save**.

### Partie C — Préparation & test local du projet Spring Boot (Tâches 5 & 6)
```powershell
cd POV-JAVA
mvn clean install
```
Construire et tester manuellement l'image Docker :
```powershell
# Option 1 : depuis POV-JAVA (après mvn clean install)
cd POV-JAVA
docker build -t agdouz/pos .
docker rm -f test-pos
docker run --name test-pos -d -p 8585:8282 agdouz/pos

# Option 2 : build multi-stage depuis la racine
docker compose up --build -d
```

### Partie D — Création du job Pipeline Jenkins (Tâches 7 & 8)
1. Dashboard Jenkins → **New Item** → nommer `my project` → sélectionner **Pipeline** → **OK**.
2. Description : `CI/CD Spring Boot + Docker`.
3. Cocher **GitHub project** et renseigner l'URL :
   `https://github.com/agdouz/TP-30-Pipeline-CICD-Jenkins-GitHub-Docker-Ngrok`
4. Dans **Build Triggers**, cocher **GitHub hook trigger for GITScm polling**.
5. Dans **Pipeline**, sélectionner **Pipeline script** et coller le contenu de [`Jenkinsfile`](./Jenkinsfile) (ou choisir *Pipeline script from SCM* pointant sur `Jenkinsfile`), puis **Save**.

### Partie E — Lancement manuel & lecture du Stage View (Tâche 9)
1. Ouvrir le job `my project` et cliquer sur **Build Now**.
2. Vérifier le déroulement des 4 étapes dans **Stage View** :
   - **Git Clone** : récupération de la branche `main` depuis GitHub.
   - **Build** : `mvn clean install` dans `POV-JAVA/`.
   - **Create Docker Image** : `docker build -t agdouz/pos .` dans `POV-JAVA/`.
   - **Run** : suppression préventive de `test-pos` puis `docker run --name test-pos -d -p 8585:8282 agdouz/pos`.

### Partie F — Exposition via ngrok & Webhook GitHub (Tâches 10 à 18)
1. **Installer ngrok** (Tâches 10 & 11) : télécharger `ngrok.exe` depuis [ngrok.com/download](https://ngrok.com/download), le placer dans `C:\ngrok` et ajouter `C:\ngrok` au `Path` Windows (optionnel).
2. **Configurer l'authtoken** (Tâche 12) :
   ```powershell
   ngrok config add-authtoken <NGROK_AUTHTOKEN>
   ```
   > **Sécurité :** Ne jamais publier ni committer son authtoken ngrok dans un dépôt Git ou un rapport public.
3. **Créer le tunnel HTTP vers Jenkins** (Tâche 13) :
   ```powershell
   ngrok http 8080
   ```
   Copier l'URL publique HTTPS générée (ex. `https://xxxx-xx-xx-xx.ngrok-free.app`). Sur le plan gratuit, cette URL change à chaque redémarrage.
4. **Configurer le Webhook GitHub** (Tâche 14) :
   Dans le dépôt GitHub → **Settings** → **Webhooks** → **Add webhook** :
   - **Payload URL** : `https://<url-ngrok>/github-webhook/`
   - **Content type** : `application/json`
   - **Which events** : *Just the push event*
   - **Active** : coché
5. **Configurer le plugin côté Jenkins** (Tâches 15 & 16) :
   - **Manage Jenkins** → **Plugins** → **Available plugins** → installer **GitHub Integration Plugin for Jenkins**.
   - **Manage Jenkins** → **System** → section GitHub / GitHub Pull Requests → **Published Jenkins URL** = `https://<url-ngrok>` (sans `/github-webhook/`) → **Save**.
6. **Tester le déclenchement automatique** (Tâches 17 & 18) :
   - Modifier `HelloController.java` (`"Hello from New Test :)"`), committer et pousser sur `main`.
   - Vérifier dans GitHub (**Webhooks** → **Recent Deliveries**) que l'événement `push` renvoie un statut HTTP `200` (ou `302`).
   - Vérifier dans Jenkins que le build se déclenche automatiquement et que les 4 étapes du **Stage View** passent au vert.

---

## 🛠️ Technologies Utilisées

- **Java 17** / **Spring Boot 3.4.3** (Web, Data JPA, Actuator, Test / MockMvc)
- **Maven 3.9.6**
- **Jenkins** (Declarative Pipeline, GitHub Integration Plugin)
- **Docker** (`eclipse-temurin:17-jre`, `maven:3.9.6-eclipse-temurin-17`) & **Docker Compose**
- **GitHub Webhooks** & **ngrok**

