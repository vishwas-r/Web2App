# Correction de l'erreur Firestore

Si vous voyez une erreur lors de la vérification du pseudo, suivez ces étapes :

1.  **Créez la base de données** :
    - Allez dans la console Firebase > **Firestore Database**.
    - Cliquez sur **Créer une base de données**.
    - Choisissez un lieu et validez.

2.  **Appliquez les règles de sécurité** :
    - Dans l'onglet **Règles** (Rules) de Firestore, copiez-collez le contenu du fichier `firestore.rules` que j'ai créé à la racine du projet.
    - Cliquez sur **Publier**.

Sans ces règles, Firebase refuse toute connexion venant de l'application Android par sécurité.
