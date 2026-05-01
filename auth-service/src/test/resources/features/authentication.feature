# language: fr
Fonctionnalité: Authentification des utilisateurs
  En tant qu'utilisateur de TransportPro
  Je veux pouvoir me connecter avec mes identifiants
  Afin d'accéder aux fonctionnalités selon mon rôle

  Contexte:
    Etant donné que l'application est démarrée
    Et que la base de données est initialisée

  Scénario: Connexion réussie avec identifiants valides
    Etant donné un utilisateur avec l'email "ahmed@transportpro.com" et le mot de passe "Password1!"
    Quand il envoie une requête de connexion
    Alors la réponse a le statut HTTP 200
    Et la réponse contient un access token
    Et la réponse contient un refresh token

  Scénario: Connexion échoue avec mauvais mot de passe
    Etant donné un utilisateur avec l'email "ahmed@transportpro.com"
    Quand il tente de se connecter avec le mot de passe "Mauvais1!"
    Alors la réponse a le statut HTTP 401
    Et le message d'erreur est "AUTH_006"

  Scénario: Blocage après 5 tentatives échouées
    Etant donné un utilisateur avec 4 tentatives échouées
    Quand il échoue une 5ème fois
    Alors son compte est bloqué
    Et la réponse a le statut HTTP 401

  Scénario: Compte bloqué ne peut pas se connecter
    Etant donné un utilisateur bloqué avec l'email "blocked@transportpro.com"
    Quand il tente de se connecter
    Alors la réponse a le statut HTTP 423
    Et le message d'erreur contient "AUTH_004"

  Scénario: Renouveler l'access token
    Etant donné un utilisateur connecté avec un refresh token valide
    Quand il envoie le refresh token
    Alors un nouvel access token est retourné
    Et le refresh token précédent est révoqué

  Plan du scénario: Mot de passe faible refusé à la création
    Quand on crée un compte avec le mot de passe "<password>"
    Alors la réponse a le statut HTTP 400
    Et le message d'erreur contient "<erreur>"

    Exemples:
      | password   | erreur                    |
      | abc        | Minimum 8 caractères      |
      | abcdefgh   | Au moins 1 majuscule      |
      | Abcdefgh   | Au moins 1 chiffre        |
      | Abcdefg1   | Au moins 1 caractère spé  |
