IGUEROT HAKODECH — version 2.0
Application Android connectée à la collection française Koulam (https://koulam.app/iguerot/)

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

5. Roue du hasard → une vraie lettre
   La roue tire un numéro uniformément parmi toutes les lettres numérotées
   du sommaire, trouve la page qui la contient et affiche CETTE lettre.
   Sans connexion : tirage parmi les lettres déjà enregistrées.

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
     (workflow .github/workflows/build-apk.yml) et lance les tests.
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
data/LetterRepository.kt téléchargement, cache, tirage aléatoire, synchronisation
ui/*                   écrans Compose (Recherche, Lettre, Roue, Favoris, Historique, Ohel)
