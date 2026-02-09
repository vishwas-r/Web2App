from firebase_functions import firestore_fn, options
from firebase_admin import initialize_app, messaging, firestore

initialize_app()

@firestore_fn.on_document_created(
    document="notifications/{docId}",
    region="us-central1" # Changez selon votre région
)
def send_emoji_notification(event: firestore_fn.Event[firestore_fn.DocumentSnapshot | None]) -> None:
    """Se déclenche quand un nouveau document est créé dans 'notifications'."""
    if event.data is None:
        return

    data = event.data.to_dict()
    from_pseudo = data.get("from_pseudo")
    to_pseudo = data.get("to_pseudo")
    emoji = data.get("emoji")

    if not from_pseudo or not to_pseudo or not emoji:
        return

    # 1. Chercher le token du destinataire dans la collection 'users'
    db = firestore.client()
    user_ref = db.collection("users").document(to_pseudo)
    user_doc = user_ref.get()

    if not user_doc.exists:
        print(f"Destinataire {to_pseudo} non trouvé.")
        return

    fcm_token = user_doc.get("fcm_token")
    if not fcm_token:
        print(f"Token FCM non trouvé pour {to_pseudo}.")
        return

    # 2. Envoyer la notification Push
    message = messaging.Message(
        notification=messaging.Notification(
            title="Nouvel Emoji !",
            body=f"{from_pseudo} vous a envoyé un {emoji}"
        ),
        token=fcm_token,
    )

    try:
        response = messaging.send(message)
        print(f"Notification envoyée avec succès : {response}")
    except Exception as e:
        print(f"Erreur lors de l'envoi : {e}")
