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
    const val INSCRIPTION_URL = ""

    /** Page de dons (tsedaka) proposée avant l'envoi d'une lettre au Ohel. */
    const val DON_URL = "https://www.ohelchabad.org/templates/donate_cdo/aid/4970020/jewish/Donate.htm"
}
