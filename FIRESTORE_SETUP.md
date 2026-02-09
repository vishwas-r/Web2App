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

## Problèmes de Connexion ("Client Offline")

Si vous recevez un message disant que le client est hors ligne :

1. **Vérifiez Internet** : Assurez-vous que votre téléphone ou émulateur a accès au Web.
2. **Émulateur** : Si vous utilisez un émulateur, essayez de le redémarrer ou de vérifier que le DNS de votre ordinateur fonctionne.
3. **Date et Heure** : Firestore échoue si l'heure de votre téléphone est incorrecte (décalage de plus de 5 minutes). Assurez-vous que l'heure est réglée sur "Automatique".
4. **VPN/Proxy** : Certains réseaux d'entreprise ou VPN bloquent les ports utilisés par Firebase.
