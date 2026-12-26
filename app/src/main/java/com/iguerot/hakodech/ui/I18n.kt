package com.iguerot.hakodech.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Langue de l'interface : français (par défaut) ou anglais. Le choix est gardé sur le téléphone. */
object Lang {
    var english by mutableStateOf(false)
        private set

    fun init(context: Context) {
        english = context.getSharedPreferences("langue", Context.MODE_PRIVATE).getBoolean("english", false)
    }

    fun toggle(context: Context) {
        english = !english
        context.getSharedPreferences("langue", Context.MODE_PRIVATE).edit().putBoolean("english", english).apply()
    }
}

/** Traduit un texte de l'interface si l'anglais est choisi ; sinon renvoie le français tel quel. */
fun tr(fr: String): String = if (Lang.english) EN[fr] ?: fr else fr

/** Pour les textes avec des nombres : on donne directement les deux versions. */
fun tr(fr: String, en: String): String = if (Lang.english) en else fr

private val EN = mapOf(
    // Onglets et barre du haut
    "Recherche" to "Search",
    "Compteur" to "Counter",
    "Favoris" to "Favorites",
    "Historique" to "History",
    "Réglages" to "Settings",
    "Retour" to "Back",

    // Accueil / recherche
    "Une nouvelle lettre publiée !" to "A new letter has been published!",
    "Touchez « Télécharger » pour les ajouter." to "Tap “Download” to add them.",
    "Télécharger" to "Download",
    "Retrouver une lettre" to "Find a letter",
    "Par thème, mot-clé ou numéro de lettre." to "By theme, keyword or letter number.",
    "Mot-clé ou numéro de lettre…" to "Keyword or letter number…",
    "Effacer" to "Clear",
    "Aucune lettre trouvée" to "No letter found",
    "1 lettre trouvée" to "1 letter found",
    "La recherche par mot-clé porte sur les lettres enregistrées sur le téléphone. " +
        "Télécharge la collection ci-dessus pour chercher dans toutes les lettres." to
        "Keyword search covers the letters saved on the phone. Download the collection above to search all the letters.",
    "Consultables hors connexion" to "Available offline",
    "Mettre en pause" to "Pause",
    "Télécharger toute la collection" to "Download the whole collection",
    "Reprendre le téléchargement" to "Resume download",
    "Une seule fois (quelques minutes, Wi-Fi conseillé). Ensuite tout fonctionne hors ligne." to
        "Only once (a few minutes, Wi-Fi recommended). After that everything works offline.",
    "Date non indiquée dans la source" to "Date not given in the source",
    "Lire la lettre  →" to "Read the letter  →",
    "Écrire au Ohel du Rabbi" to "Write to the Rebbe's Ohel",

    // Thèmes
    "Guérison" to "Healing",
    "Santé" to "Health",
    "Parnassa" to "Parnassa",
    "Bitachon" to "Bitachon",
    "Joie" to "Joy",
    "Famille" to "Family",
    "Mariage" to "Marriage",
    "Éducation" to "Education",
    "Étude de la Torah" to "Torah study",
    "Mezouzot & Tefilines" to "Mezuzot & Tefillin",
    "Tsedaka" to "Tzedakah",
    "Inquiétude" to "Worry",

    // Boîte de tsedaka
    "Tsedaka du Ohel" to "Ohel Tzedakah",
    "Touchez la boîte pour donner au Ohel du Rabbi" to "Tap the box to give to the Rebbe's Ohel",
    "Le don se fait sur le site officiel du Ohel (ohelchabad.org)." to "Donations are made on the Ohel's official website (ohelchabad.org).",

    // Lettre
    "COMPLÉMENTS" to "SUPPLEMENTS",
    "Préparation…" to "Preparing…",
    "Pause" to "Pause",
    "Reprendre" to "Resume",
    "Écouter la lettre" to "Listen to the letter",
    "Je te lis la lettre" to "I'll read you the letter",
    "Arrêter" to "Stop",
    "Préparation de la voix Aurore…" to "Preparing the Aurore voice…",
    "RÉFÉRENCE" to "REFERENCE",
    "Partager" to "Share",
    "Partager la lettre" to "Share the letter",
    "Traduction : koulam.app" to "Translation: koulam.app",
    "Retirer des favoris" to "Remove from favorites",
    "Ajouter aux favoris" to "Add to favorites",

    // Compteur
    "Le compteur des lettres" to "The letter counter",
    "LETTRE N°" to "LETTER NO.",
    "Les lettres défilent…" to "The letters are rolling…",
    "Lancer le compteur" to "Start the counter",
    "Il n'y a rien en dehors de Lui.\nC'est Lui qui dirige tout, même ce compteur." to
        "There is nothing besides Him.\nHe guides everything, even this counter.",
    "Lire la lettre" to "Read the letter",
    "RÉFÉRENCE" to "REFERENCE",
    "Le compteur s'arrête sur une vraie lettre, avec son numéro, sa date et son texte intégral. " +
        "Sans connexion, il choisit parmi les lettres déjà enregistrées sur le téléphone." to
        "The counter stops on a real letter, with its number, date and full text. " +
        "Offline, it chooses among the letters already saved on the phone.",

    // Favoris / historique
    "Mes lettres favorites" to "My favorite letters",
    "Aucune lettre favorite pour le moment.\nOuvre une lettre et touche le cœur pour la garder ici." to
        "No favorite letters yet.\nOpen a letter and tap the heart to keep it here.",
    "Lettres consultées" to "Letters read",
    "Les lettres que tu ouvres apparaîtront ici." to "The letters you open will appear here.",
    "Effacer l'historique ?" to "Clear the history?",
    "Les favoris ne seront pas touchés." to "Favorites will not be affected.",
    "Annuler" to "Cancel",

    // Ohel
    "Demande de bénédiction" to "Request for a blessing",
    "Envoyer une lettre au Ohel du Rabbi" to "Send a letter to the Rebbe's Ohel",
    "Lettre au Ohel" to "Letter to the Ohel",
    "Les lettres envoyées à Ohel Chabad Lubavitch sont déposées au Ohel du Rabbi peu après leur réception. " +
        "Indique le nom et le nom de la mère de chaque personne (de préférence le nom juif). La lettre peut être écrite en n'importe quelle langue." to
        "Letters sent to Ohel Chabad Lubavitch are placed at the Rebbe's Ohel shortly after they arrive. " +
        "Give the name and the mother's name of each person (preferably the Hebrew name). The letter may be written in any language.",
    "Pour qui ?" to "For whom?",
    "Prénom" to "First name",
    "Nom de la mère" to "Mother's name",
    "Retirer" to "Remove",
    "Ajouter une personne" to "Add a person",
    "Laisser vide si la demande concerne seulement le signataire." to "Leave empty if the request is only for the signer.",
    "Ta demande" to "Your request",
    "Ex. une bénédiction pour la guérison, la Parnassa, la réussite…" to "E.g. a blessing for healing, Parnassa, success…",
    "Bonne résolution / mitsva ajoutée (facultatif)" to "Good resolution / added mitzvah (optional)",
    "Signataire" to "Signer",
    "Ton prénom" to "Your first name",
    "Nom de ta mère" to "Your mother's name",
    "Il est de coutume de donner la tsedaka avant d'écrire au Rabbi." to "It is customary to give tzedakah before writing to the Rebbe.",
    "Faire un don au Ohel" to "Donate to the Ohel",
    "Remplis ta demande, ton prénom et le nom de ta mère." to "Fill in your request, your first name and your mother's name.",
    "Ta messagerie s'ouvre avec la lettre prête : vérifie-la puis appuie sur Envoyer." to
        "Your email app opens with the letter ready: check it, then tap Send.",
    "Autres moyens d'envoi" to "Other ways to send",
    "Formulaire en ligne Ohel Chabad" to "Ohel Chabad online form",
    "Comment écrire une lettre (ohelchabad.org)" to "How to write a letter (ohelchabad.org)",
    "Envoyer la lettre au Ohel" to "Send the letter to the Ohel",

    // Bienvenue
    "Les lettres du Rabbi de Loubavitch en français" to "The letters of the Lubavitcher Rebbe, in French",
    "Bienvenue" to "Welcome",
    "Pour entrer dans l'application, indique ton prénom et ton adresse e-mail." to "To enter the app, give your first name and your email address.",
    "Adresse e-mail" to "Email address",
    "Adresse e-mail invalide" to "Invalid email address",
    "Je souhaite être prévenu(e) par e-mail des nouvelles lettres et des mises à jour." to
        "I would like to be told by email about new letters and updates.",
    "Entrer" to "Enter",
    "Ton prénom et ton e-mail sont transmis à l'éditeur de l'application, uniquement pour " +
        "te tenir informé(e) si tu as coché la case. Ils ne sont ni vendus ni partagés. " +
        "Tu peux demander leur suppression à tout moment (bouton WhatsApp dans les réglages)." to
        "Your first name and email are sent to the app's publisher, only to keep you informed if you ticked the box. " +
        "They are neither sold nor shared. You can ask for them to be deleted at any time (WhatsApp button in Settings).",

    // Réglages
    "Lecture" to "Reading",
    "Bouton « Écouter la lettre »" to "“Listen to the letter” button",
    "Lecture des lettres à voix haute." to "Read the letters aloud.",
    "Voix Aurore" to "Aurore voice",
    "Voix française naturelle (Internet la première fois, puis gardée sur le téléphone). Désactivée : voix du téléphone." to
        "Natural French voice (Internet the first time, then kept on the phone). Off: the phone's voice.",
    "Essai en cours…" to "Testing…",
    "Tester la voix Aurore" to "Test the Aurore voice",
    "Ceci est un exemple de texte à cette taille." to "This is a sample of text at this size.",
    "Alertes" to "Alerts",
    "Nouvelles lettres" to "New letters",
    "Être prévenu(e) quand de nouvelles lettres sont publiées." to "Be notified when new letters are published.",
    "Mon profil" to "My profile",
    "Recevoir les nouvelles par e-mail" to "Receive news by email",
    "Enregistrer" to "Save",
    "Nous contacter" to "Contact us",
    "Les numéros WhatsApp seront ajoutés prochainement." to "WhatsApp numbers will be added soon.",
    "Partager l'application" to "Share the app",
    "Le lien de téléchargement sera ajouté prochainement." to "The download link will be added soon.",
    "À propos" to "About",
    "Les lettres du Rabbi de Loubavitch en français." to "The letters of the Lubavitcher Rebbe, in French.",
    "Traductions : koulam.app" to "Translations: koulam.app",
    "Langue" to "Language",

    // Traduction automatique des lettres
    "Traduction automatique en cours…" to "Automatic translation in progress…",
)
