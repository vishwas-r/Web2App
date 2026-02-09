# Instructions pour déployer la Cloud Function

Cette fonction permet d'envoyer les notifications Push sans serveur externe.

## Prérequis
1. Avoir le **Plan Blaze** (Pay-as-you-go) sur Firebase (nécessaire pour les Cloud Functions, mais il y a un quota gratuit généreux).
2. Installer Firebase CLI : `npm install -g firebase-tools`
3. Se connecter : `firebase login`

## Déploiement
1. Dans la console Firebase, activez **Firestore** et **Cloud Functions**.
2. Initialisez les fonctions dans votre projet :
   ```bash
   firebase init functions
   ```
   - Choisissez Python.
   - Utilisez le fichier `main.py` fourni ici.
3. Déployez :
   ```bash
   firebase deploy --only functions
   ```

Une fois déployée, dès qu'un utilisateur clique sur un emoji dans l'app, Firestore créera un document et cette fonction enverra instantanément la notification !
