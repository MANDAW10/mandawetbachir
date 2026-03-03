# Chat ISI - Documentation Technique 
Application de messagerie instantanée client-serveur avec architecture JavaFX.

##  Architecture des Dossiers
- `/controller/` : Gere les interfaces graphiques (Login, Register, Chat, Admin).
- `/model/` : Contient les entités (tables) de la base de donnÃ©es.
- `/serveur/` : Logique coté serveur pour accepter les sockets et transférer les messages.
- `/service/` : Services métier (ClientSocket, auth, actions BDD).
- `/utils/` : Boite à outils (hashage de mots de passe, gestion du théme sombre/clair).
- `/resources/` : Toutes vos vues `.fxml`, la feuille de style `.css` et vos images `assets/`.

---

##  Classes Principales & Leurs Variables Clés

### 1. `model/User.java` (Entité Utilisateur)
Classe métier servant de modéle pour un compte utilisateur, relié à la table `utilisateurs`.
- `id` : Identifiant unique auto-généré en base.
- `nomUtilisateur` : Le pseudo unique avec lequel l'utilisateur se connecte.
- `motDePasse` : Le mot de passe (haché en SHA-256 via `PasswordUtil`), jamais stocké en clair.
- `role` : L'autorisation accordée au compte (`ADMIN` ou `USER`).
- `statutValidation` : `EN_ATTENTE` par défaut. L'Admin doit le `VALIDER` pour autoriser l'accés.
- `statutUtilisateur` : Indique si l'utilisateur est actuellement `ONLINE` ou `OFFLINE`.
- `dateCreation` : Horodatage de l'inscription pour les statistiques.

### 2. `model/Message.java` (Entité Message)
Réplique la table `messages_chat` de la base de données.
- `id` : Identifiant auto-incrémenté de la ligne de texte.
- `expediteur` : Lié au `User` source grÃ¢ce à une contrainte de clé étrangère (OneToMany).
- `destinataire` : Lié au `User` cible.
- `contenu` : Le message textuel en lui-mÃªme.
- `dateEnvoi` : Heure exacte d'envoi.
- `statutMessage` : `ENVOYE` par défaut (réservé pour une amélioration future de lecture).

### 3. `serveur/ChatServeur.java` (Serveur Réseau)
C'est le fichier que l'administrateur réseau doit maintenir actif pour que les clients se parlent.
- `clients` : `Map<String, Socket>` gardant en mémoire la connexion réseau (Socket) de chaque utilisateur connecté.
- `serverSocket` : Le port principal configuré sur la porte d'écoute locale `5000`.

### 4. `service/ClientSocket.java` (Pont Coté Client)
Ce composant gère l'aspect "Réseau" directement depuis le code JavaFX de l'utilisateur.
- `socket` : Le tuyau de connexion vers le serveur central.
- `out` et `in` : Flux d'écriture (`out`) et de lecture (`in`) pour traiter ce qui entre et sors du réseau.
- `messageQueue` : Une file d'attente sécurisée récoltant les messages entrants pour les traiter petit à petit.
- `onDisconnect` : Une méthode de sécurité déclenchée si le serveur crash.

### 5. `controller/ChatController.java` (L'interface ChatFX)
C'est le "cerveau" de la fenétre de discussion active.
- `noeudPrincipal` : Le fondement visuel (`BorderPane`) de l'Interface Entière permettant d'adopter des feuilles CSS/Themes facilement.
- `boiteMessages` : C'est ici que l'historique visuel réel est accumulé.
- `currentUser` : Les informations réelles du profil que vous manipulez.
- `chosenContact` : Conserve en mémoire l'objectif sur la liste de gauche sélectionnée; on vérifie ce choix au moment ou on clique sur Envoyer.

### 6. `utils/PasswordUtil.java` et `ThemeManager.java` 
- `hashPassword()` : Prends votre texte ("monChat"), l'avale, et recrache une valeur incohérente pour que PostgreSQL ne sache jamais la vérité ("9298Hh12xG...").
- `applyTheme()` et `toggleTheme()`: Va lire la requéte de l'utilisateur sur une propriété statique `isDarkMode`, et inverse complétement la lecture graphique de l'Interface (CSS).
