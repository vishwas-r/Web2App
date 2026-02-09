import os
from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy
import firebase_admin
from firebase_admin import credentials, messaging

app = Flask(__name__)

# Configuration
# PostgreSQL (Neon) connection string should be provided via environment variable
# e.g., postgresql://user:password@host/dbname?sslmode=require
app.config['SQLALCHEMY_DATABASE_URI'] = os.environ.get('DATABASE_URL', 'postgresql://localhost/emojiapp')
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False

db = SQLAlchemy(app)

# Firebase Admin SDK initialization
firebase_cred_path = os.environ.get('FIREBASE_SERVICE_ACCOUNT_JSON', 'service-account.json')

if os.path.exists(firebase_cred_path):
    cred = credentials.Certificate(firebase_cred_path)
    firebase_admin.initialize_app(cred)
    print(f"Firebase initialized with: {firebase_cred_path}")
else:
    try:
        # Try to initialize with default credentials (useful for some cloud environments)
        firebase_admin.initialize_app()
        print("Firebase initialized with default credentials")
    except Exception as e:
        print(f"CRITICAL: Firebase Admin SDK not initialized. Push notifications will fail. Error: {e}")
        print("Please place 'service-account.json' in this directory or set FIREBASE_SERVICE_ACCOUNT_JSON env var.")

# Database Model
class User(db.Model):
    pseudo = db.Column(db.String(50), primary_key=True)
    fcm_token = db.Column(db.Text, nullable=False)

    def __init__(self, pseudo, fcm_token):
        self.pseudo = pseudo
        self.fcm_token = fcm_token

# Create tables
with app.app_context():
    db.create_all()

@app.route('/register', methods=['POST'])
def register():
    data = request.json
    pseudo = data.get('pseudo')
    fcm_token = data.get('fcm_token')

    if not pseudo or not fcm_token:
        return jsonify({"error": "Missing data"}), 400

    user = User.query.filter_by(pseudo=pseudo).first()
    if user:
        user.fcm_token = fcm_token
    else:
        user = User(pseudo=pseudo, fcm_token=fcm_token)
        db.session.add(user)

    db.session.commit()
    return jsonify({"message": "User registered"}), 200

@app.route('/search/<pseudo>', methods=['GET'])
def search(pseudo):
    user = User.query.filter_by(pseudo=pseudo).first()
    if user:
        return jsonify({"message": "User found"}), 200
    else:
        return jsonify({"error": "User not found"}), 404

@app.route('/send', methods=['POST'])
def send_emoji():
    data = request.json
    from_pseudo = data.get('from_pseudo')
    to_pseudo = data.get('to_pseudo')
    emoji = data.get('emoji')

    if not from_pseudo or not to_pseudo or not emoji:
        return jsonify({"error": "Missing data"}), 400

    recipient = User.query.filter_by(pseudo=to_pseudo).first()
    if not recipient:
        return jsonify({"error": "Recipient not found"}), 404

    # Send Push Notification via Firebase
    message = messaging.Message(
        notification=messaging.Notification(
            title="Nouvel Emoji !",
            body=f"{from_pseudo} vous a envoyé un {emoji}"
        ),
        token=recipient.fcm_token,
    )

    try:
        response = messaging.send(message)
        return jsonify({"message": "Notification sent", "fcm_id": response}), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=int(os.environ.get('PORT', 5000)))
