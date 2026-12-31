IGUEROT HAKODECH — version 2.25
Application Android connectée à la collection française Koulam (https://koulam.app/iguerot/)

==================================================================
NOUVEAUTÉS DE LA VERSION 2.25
- 5 langues : français, anglais, hébreu, espagnol, russe (menu du drapeau, à côté des réglages).
- En hébreu, l'écran passe de droite à gauche.
- Chaque lettre a une traduction automatique dans la langue choisie, clairement indiquée,
  au-dessus du texte français de koulam.app.

NOUVEAUTÉS DE LA VERSION 2.24
- Page du Ohel : le bouton « Faire un don au Ohel » mène directement à la boîte de tsedaka de l'accueil.

NOUVEAUTÉS DE LA VERSION 2.23
- La boîte de tsedaka du 770 apparaît aussi dans la page « Demande de bénédiction ».

NOUVEAUTÉS DE LA VERSION 2.22
- Boîte de tsedaka en forme du 770, couleur argent, avec צדקה sur le socle.

NOUVEAUTÉS DE LA VERSION 2.21
- Bouton drapeau 🇬🇧 EN à côté de la roue des réglages : toute l'application passe en anglais.
- Chaque lettre a alors une traduction anglaise automatique (faite sur le téléphone),
  clairement indiquée, au-dessus du texte français de koulam.app.

NOUVEAUTÉS DE LA VERSION 2.20
- Boîte de tsedaka royale en argent ciselé, avec couronne en or.
- Vrai bruit de pièce qui tombe et rebondit dans la boîte.

NOUVEAUTÉS DE LA VERSION 2.19
- « Partager » envoie maintenant la lettre entière (numéro, date, texte, référence) :
  l'ami reçoit bien la même lettre.
- Boîte « Tsedaka du Ohel », avec OHEL écrit sur la boîte.

NOUVEAUTÉS DE LA VERSION 2.18
- Cible Android 16 (niveau 36), comme l'exige Google Play.

NOUVEAUTÉS DE LA VERSION 2.17
- Boîte de tsedaka en relief sur l'accueil : bruit de la pièce, puis page de dons du Ohel.

NOUVEAUTÉS DE LA VERSION 2.16
- Nom de package com.iguerothakodech, celui enregistré sur Google Play.
  Attention : c'est une nouvelle application pour le téléphone ; désinstaller l'ancienne une fois.

NOUVEAUTÉS DE LA VERSION 2.15
- Android 7 minimum, comme l'exige Google Play.

NOUVEAUTÉS DE LA VERSION 2.14
- Le bandeau de l'accueil et du compteur reprend exactement l'image du modèle de Moty
  (le Rabbi lisant une lettre, « Une lettre. Une prière. », bouton doré, vague).

NOUVEAUTÉS DE LA VERSION 2.13
- La roue est remplacée par un compteur : les numéros des lettres défilent au hasard,
  ralentissent, puis s'arrêtent sur une vraie lettre. En dessous : numéro, date,
  référence et bouton « Lire la lettre ». Le bandeau de l'accueil est repris en haut.
- L'onglet « Roue » s'appelle maintenant « Compteur ».

NOUVEAUTÉS DE LA VERSION 2.12
- Nouvelle page d'accueil selon votre modèle : bandeau noir et or, photo du Rabbi
  au Ohel en sépia, « Une lettre. Une prière. », bouton doré « Écrire au Ohel du Rabbi »,
  vague dorée, partie parchemin (recherche, thèmes, carte « lettres disponibles »).
- Barres du haut et du bas en bleu nuit, icônes dorées, onglet choisi en vert.

NOUVEAUTÉS DE LA VERSION 2.11
==================================================================

- La voix Aurore vient maintenant du serveur Firebase de l'application
  Rappelle-moi : https://europe-west1-rappellemoi-f238b.cloudfunctions.net/speak
  (POST {"text": ...} → MP3). Aucune clé ni aucun compte dans l'application.
- Lettres découpées en morceaux de 2 400 caractères au plus, coupés en fin de
  phrase, joués l'un après l'autre (le suivant est préparé pendant la lecture).
- Chaque morceau est gardé sur le téléphone : une lettre déjà écoutée n'est
  jamais redemandée au serveur (économie de crédits, écoute hors ligne).
- Serveur indisponible : lecture avec la voix française du téléphone.
- Surlignage : la phrase en cours avec Aurore, le mot en cours avec la voix
  du téléphone. « Je te lis la lettre » à côté du bouton.
- Le dossier serveur-voix (Netlify) n'est plus utilisé par l'application.

==================================================================
NOUVEAUTÉS DE LA VERSION 2.4
==================================================================

- Voix « Aurore » (ElevenLabs) pour « Écouter la lettre », avec pause,
  reprise et arrêt. La clé ElevenLabs reste sur un serveur sécurisé
  (dossier serveur-voix, projet Netlify iguerot-aurore) : jamais dans l'APK.
- Cache double : chaque passage est fabriqué une seule fois sur le serveur
  (partagé par tous) et gardé sur le téléphone (réécoute hors ligne, sans frais).
- Sans Internet ou si le serveur ne répond pas : voix du téléphone en secours.
- Réglages : interrupteur « Voix Aurore ».
- Bouton « Partager l'application » (réglages) ; lien à mettre dans Config.kt
  (PARTAGE_URL).
- Mention de la source rendue discrète.
Configuration du serveur vocal : voir serveur-voix/LISEZMOI.txt

==================================================================
NOUVEAUTÉS DE LA VERSION 2.3
==================================================================

- Nouvelle présentation émeraude et or : bandeaux en dégradé, filets dorés,
  titres en caractères à empattement.
- Nouvelle roue des 12 tribus : anneau d'or perlé, parts émeraude, médaillon
  יעקב, index doré. « אין עוד מלבדו — Ein Od Milvado » remplace le mot hasard.
- Photo du Rabbi au Ohel sur le bouton et l'écran de demande de bénédiction
  (fichier app/src/main/res/drawable-nodpi/photo_ohel.jpg, fourni par
  l'éditeur ; vérifier les droits de la photo avant une diffusion publique).
- Clé de signature permanente (app/iguerot-release.jks) : à partir de cette
  version, chaque nouvel APK s'installe par-dessus le précédent, sans
  désinstaller. NE JAMAIS SUPPRIMER CE FICHIER (en garder une copie).
  Seule l'installation de la 2.3 demande une dernière désinstallation.

==================================================================
NOUVEAUTÉS DE LA VERSION 2.2
==================================================================

- Accueil : au premier lancement, prénom + e-mail obligatoires, et une case
  (non cochée par défaut) « être prévenu(e) des nouvelles lettres ».
- Liste des inscrits envoyée dans votre tableau Google Sheets (voir plus bas).
- Alerte « nouvelles lettres » : vérification automatique une fois par jour
  et à chaque ouverture ; notification + bandeau « Télécharger ».
- « Écouter la lettre » : lecture à voix haute (voix française d'Android,
  hors ligne), avec pause, reprise et arrêt. Désactivable dans les réglages.
- Roue des 12 tribus en hébreu, avec יעקב au centre.
- בס״ד en haut à droite de chaque écran.
- Roue dentée (en haut à gauche) : réglages voix, taille du texte, alertes,
  profil, boutons WhatsApp, à propos.
- Encadré Tsedaka avant l'envoi d'une lettre au Ohel, avec lien vers la page
  de dons officielle d'Ohel Chabad.

PERSONNALISER (un seul fichier : app/src/main/java/com/iguerot/hakodech/Config.kt)
  WHATSAPP_FRANCE / WHATSAPP_ISRAEL : vos numéros, chiffres seulement,
    ex. "33612345678" et "972501234567". Vides = boutons masqués.
  INSCRIPTION_URL : adresse de votre tableau (étapes ci-dessous).
  DON_URL : page de dons (par défaut celle d'Ohel Chabad).
  Sur GitHub : ouvrir le fichier, crayon, modifier, « Commit changes » →
  le nouvel APK se fabrique tout seul dans « Actions ».

LISTE DES INSCRITS DANS GOOGLE SHEETS (gratuit, 5 minutes)
  1. Créer un tableau vide sur sheets.google.com (ex. « Inscrits Iguerot »).
  2. Menu Extensions > Apps Script. Effacer le contenu, coller le contenu du
     fichier google-sheets/inscriptions.gs, enregistrer.
  3. Déployer > Nouveau déploiement > roue dentée « Application Web ».
     Exécuter en tant que : Moi. Qui a accès : Tout le monde. Déployer,
     autoriser avec votre compte Google.
  4. Copier l'adresse qui finit par /exec et la coller dans Config.kt
     (INSCRIPTION_URL = "https://script.google.com/macros/s/.../exec").
  Les inscriptions faites avant cette étape restent en attente sur les
  téléphones et partent automatiquement après la mise à jour.

==================================================================
CE QUE FAIT L'APPLICATION
==================================================================

1. Lettres réelles, une par une
   L'application lit les pages de koulam.app et y repère chaque lettre
   individuelle (titre « Lettre n°X »). Pour chaque lettre, elle conserve :
   numéro, ligne de date/lieu, texte intégral (notes comprises) et référence.
   Le texte est repris TEL QUEL depuis la source : rien n'est rédigé,
   résumé, traduit ou complété par l'application.

2. Téléchargement de la collection (une seule fois)
   Onglet Recherche → « Télécharger toute la collection ».
   Les 448 pages sont lues puis enregistrées sur le téléphone (quelques
   minutes, Wi-Fi conseillé). Le téléchargement peut être mis en pause et
   reprend là où il s'était arrêté. Ensuite, tout fonctionne hors ligne.

3. Recherche rapide par mots-clés
   - Index plein texte SQLite (FTS4) : quelques millisecondes sur ~9 000 lettres.
   - Insensible aux accents et aux majuscules (guerison = Guérison).
   - Translittérations reconnues : Bita'hon = Bitahon = Bitachon.
   - Thèmes en un geste : Guérison, Santé, Parnassa, Bitachon, Joie,
     Famille, Mariage, Éducation, Étude de la Torah, Mezouzot & Tefilines,
     Tsedaka, Inquiétude. Chaque thème élargit la recherche à plusieurs
     formes (la liste des termes utilisés est affichée sous les résultats).
   - Plusieurs mots = lettres contenant tous les mots.
   - Un numéro (« 1234 », « n°1234 », « lettre 1234 ») ouvre directement la
     lettre, en téléchargeant sa page si nécessaire.
   - Les mots trouvés sont surlignés en or dans l'extrait et dans la lettre.

4. Affichage d'une lettre
   Numéro, date (ou « Date non indiquée dans la source »), texte intégral
   sélectionnable, taille du texte réglable, et un encadré RÉFÉRENCE avec :
   la ligne de référence publiée par Koulam, l'adresse exacte de la page
   source, la date à laquelle le texte a été repris, un bouton
   « Vérifier sur koulam.app » et un bouton de partage de la référence.

5. Roue des 12 tribus → une vraie lettre (Ein Od Milvado)
   La roue tire un numéro uniformément parmi toutes les lettres numérotées
   du sommaire, trouve la page qui la contient et affiche CETTE lettre.
   Sans connexion : la roue choisit parmi les lettres déjà enregistrées.

6. Favoris et historique
   Cœur dans l'en-tête d'une lettre pour l'ajouter aux favoris.
   L'historique garde les 300 dernières lettres consultées (effaçable).

7. Présentation vert forêt et or conservée, nouvelle icône d'application.

8. Demande de bénédiction au Ohel du Rabbi
   Bouton en haut de l'écran Recherche. Formulaire : personnes concernées
   (prénom + nom de la mère), demande, bonne résolution facultative,
   signataire (mémorisé). « Envoyer » ouvre la messagerie du téléphone avec
   la lettre prête, adressée à ohel@ohelchabad.org (adresse officielle
   d'Ohel Chabad Lubavitch). Fax, adresse postale et formulaire en ligne
   sont aussi indiqués.

   Image : une illustration du Ohel est fournie. Pour mettre votre propre
   photo, copiez-la sous le nom photo_ohel.jpg (ou .png / .webp) dans
   app/src/main/res/drawable-nodpi/ (dossier à créer) puis recompilez : elle remplace
   automatiquement l'illustration, sur le bouton et dans l'écran.


==================================================================
OBTENIR L'APK
==================================================================

Méthode A — Android Studio
  1. Ouvrir ce dossier dans Android Studio (Ladybug ou plus récent).
  2. Attendre la synchronisation Gradle.
  3. Build > Build App Bundle(s) / APK(s) > Build APK(s).
  4. APK : app/build/outputs/apk/debug/app-debug.apk
     (ou ./gradlew assembleRelease → app/build/outputs/apk/release/app-release.apk,
      déjà signé et installable directement).

Méthode B — sans rien installer (GitHub)
  1. Déposer ce dossier dans un dépôt GitHub.
  2. L'onglet « Actions » construit automatiquement l'APK
     (workflow .github/workflows/main.yml) et lance les tests.
  3. Télécharger l'artefact « IguerotHakodech-apk ».

Installation sur le téléphone : copier l'APK, l'ouvrir, autoriser
« Installer des applications inconnues » si Android le demande.

Package : com.iguerot.hakodech — Android 6.0 (API 23) minimum.
L'APK release est signé avec la clé de debug : parfait pour un usage
personnel ; pour le Play Store, configurer votre propre clé de signature.

==================================================================
FIDÉLITÉ À LA SOURCE — À SAVOIR
==================================================================

- Aucune lettre et aucun texte ne sont intégrés dans l'application :
  tout provient de koulam.app au moment du téléchargement.
- Koulam ne publie pas de référence de volume/page d'Iguerot Kodesh :
  l'application affiche donc la référence telle que Koulam la donne
  (« Iguerot Kodesh du Rabbi de Loubavitch — lettre n°X, traduction
  française ») et l'adresse de la page, sans rien ajouter.
- Certaines lettres comportent « (...) » sur le site : ces coupures
  viennent de la source et sont conservées telles quelles.
- La ligne de date est reconnue automatiquement (mois hébraïques ou
  français, années 57xx/19xx, « Rédigée… »). Si une lettre n'a pas de
  date sur le site, l'application l'indique au lieu d'en inventer une.
- Les pages « Compléments » (446 à 448) n'ont pas de numéros : leurs
  lettres sont affichées sous leur titre d'origine.
- Si Koulam modifie la mise en page de son site, seul le fichier
  app/src/main/java/com/iguerot/hakodech/core/KoulamParser.kt est à
  ajuster ; les tests (app/src/test) vérifient l'analyse.
- Droits : les traductions appartiennent à Koulam. L'enregistrement sur
  le téléphone sert la lecture personnelle. Avant toute diffusion
  publique de l'application, obtenir l'accord de Koulam.

==================================================================
ORGANISATION DU CODE
==================================================================

core/KoulamParser.kt   lecture du sommaire et découpage des pages en lettres
core/Search.kt         thèmes, construction des recherches, surlignage
core/TextNorm.kt       normalisation (accents, apostrophes, hébreu)
data/LetterDatabase.kt base SQLite : lettres, index FTS4, favoris, historique
data/LetterRepository.kt téléchargement, cache, roue, synchronisation
ui/*                   écrans Compose (Recherche, Lettre, Roue, Favoris, Historique, Ohel)
