# Backend EmojiApp (Flask)

Ce dossier contient l'API nécessaire pour faire fonctionner l'application Android d'Emojis.

## Configuration Firebase

1. Allez dans la [Console Firebase](https://console.firebase.google.com/).
2. Paramètres du projet > **Comptes de service**.
3. Cliquez sur **Générer une nouvelle clé privée**.
4. Téléchargez le fichier et renommez-le en `service-account.json`.
5. Placez ce fichier dans ce dossier `backend/`.

## Configuration Base de Données (PostgreSQL)

L'application utilise SQLAlchemy. Pour Neon (ou tout autre PostgreSQL) :
- Récupérez votre chaîne de connexion (Connection String).
- Définissez la variable d'environnement `DATABASE_URL`.
  - Exemple : `export DATABASE_URL=postgresql://user:password@host/dbname?sslmode=require`

## Installation Locale

1. Installez les dépendances :
   ```bash
   pip install -r requirements.txt
   ```
2. Lancez l'application :
   ```bash
   python app.py
   ```

## Déploiement

Vous pouvez déployer ce dossier sur Render, Heroku ou Railway.
- Assurez-vous de configurer `DATABASE_URL` et `FIREBASE_SERVICE_ACCOUNT_JSON` (ou de copier le fichier `service-account.json`) dans votre environnement de déploiement.
