package com.iguerot.hakodech

/**
 * RÉGLAGES À PERSONNALISER — c'est le seul fichier à modifier.
 * (Sur GitHub : ouvrir ce fichier, cliquer sur le crayon, modifier, « Commit changes » :
 *  l'APK se reconstruit tout seul.)
 */
object Config {
    /** Numéros WhatsApp au format international, chiffres seulement, sans « + » ni espaces.
     *  Exemple France : "33612345678" — Israël : "972501234567". Vide = bouton masqué. */
    const val WHATSAPP_FRANCE = ""
    const val WHATSAPP_ISRAEL = ""

    /** Adresse de l'application web Google Apps Script qui ajoute prénom + e-mail
     *  dans votre tableau Google Sheets (voir README_FR.txt, « Liste des inscrits »).
     *  Vide = les inscriptions restent en attente sur le téléphone et partiront
     *  automatiquement dès qu'une adresse sera renseignée dans une future version. */
    const val INSCRIPTION_URL = "https://script.google.com/macros/s/AKfycbwmQh6Z0nnDWTwlrYFqO8x-ldkvcUk2CO1Dyw9kHsP_JEWPNyA94V22dhTlIzkErxurEw/exec"

    /** Serveur vocal Firebase de l'application Rappelle-moi (voix Aurore d'ElevenLabs).
     *  POST {"text": "..."} → audio MP3. Les clés restent sur le serveur, rien ici.
     *  Vide = l'application utilise la voix du téléphone. */
    const val VOIX_URL = "https://europe-west1-rappellemoi-f238b.cloudfunctions.net/speak"
    /** Taille maximale d'un morceau envoyé au serveur (limite du serveur : 2 500). */
    const val VOIX_MAX_CARACTERES = 2400

    /** Lien de téléchargement de l'APK pour le bouton « Partager l'application »
     *  (ex. lien Google Drive partagé « Tous les utilisateurs disposant du lien »). */
    const val PARTAGE_URL = ""

    /** Page de dons (tsedaka) proposée avant l'envoi d'une lettre au Ohel. */
    const val DON_URL = "https://www.ohelchabad.org/templates/donate_cdo/aid/4970020/jewish/Donate.htm"
}
