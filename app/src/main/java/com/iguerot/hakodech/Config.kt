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

    /** Serveur vocal (voix Aurore d'ElevenLabs). La clé ElevenLabs n'est PAS ici :
     *  elle reste sur le serveur Netlify (variable ELEVENLABS_API_KEY).
     *  Vide = l'application utilise la voix du téléphone. */
    const val VOIX_URL = "https://iguerot-aurore.netlify.app/voix"
    /** Jeton qui identifie l'application auprès du serveur vocal (variable APP_TOKEN sur Netlify). */
    const val VOIX_TOKEN = "ihk_HOFXxFcl3W18kmHbqNCOvqqYg2rDO7pU"

    /** Lien de téléchargement de l'APK pour le bouton « Partager l'application »
     *  (ex. lien Google Drive partagé « Tous les utilisateurs disposant du lien »). */
    const val PARTAGE_URL = ""

    /** Page de dons (tsedaka) proposée avant l'envoi d'une lettre au Ohel. */
    const val DON_URL = "https://www.ohelchabad.org/templates/donate_cdo/aid/4970020/jewish/Donate.htm"
}
