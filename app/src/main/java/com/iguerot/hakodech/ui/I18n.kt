package com.iguerot.hakodech.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Les langues de l'application. Le français est la langue d'origine (traduction de koulam.app). */
enum class AppLang(val code: String, val flag: String, val label: String, val rtl: Boolean = false) {
    FR("fr", "🇫🇷", "Français"),
    EN("en", "🇬🇧", "English"),
    HE("he", "🇮🇱", "עברית", rtl = true),
    ES("es", "🇪🇸", "Español"),
    RU("ru", "🇷🇺", "Русский"),
}

/** Langue choisie, gardée sur le téléphone. */
object Lang {
    var current by mutableStateOf(AppLang.FR)
        private set

    val english: Boolean get() = current == AppLang.EN
    val isFrench: Boolean get() = current == AppLang.FR

    fun init(context: Context) {
        val p = context.getSharedPreferences("langue", Context.MODE_PRIVATE)
        val code = p.getString("code", null) ?: if (p.getBoolean("english", false)) "en" else "fr"
        current = AppLang.values().firstOrNull { it.code == code } ?: AppLang.FR
    }

    fun set(context: Context, lang: AppLang) {
        current = lang
        context.getSharedPreferences("langue", Context.MODE_PRIVATE).edit().putString("code", lang.code).apply()
    }
}

private fun pick(arr: Array<String>): String? = when (Lang.current) {
    AppLang.FR -> null
    AppLang.EN -> arr[0]
    AppLang.HE -> arr[1]
    AppLang.ES -> arr[2]
    AppLang.RU -> arr[3]
}

/** Traduit un texte de l'interface dans la langue choisie ; en français, il reste tel quel. */
fun tr(fr: String): String = T[fr]?.let { pick(it) } ?: fr

/** Texte avec des nombres : modèle français avec {0}, {1}… et ses valeurs. */
fun trn(template: String, vararg args: Any): String {
    var s = TT[template]?.let { pick(it) } ?: template
    args.forEachIndexed { i, a -> s = s.replace("{$i}", a.toString()) }
    return s
}

// français → anglais, hébreu, espagnol, russe
private val T: Map<String, Array<String>> = mapOf(
    "Recherche" to arrayOf("Search", "חיפוש", "Buscar", "Поиск"),
    "Compteur" to arrayOf("Counter", "מונה", "Contador", "Счётчик"),
    "Favoris" to arrayOf("Favorites", "מועדפים", "Favoritos", "Избранное"),
    "Historique" to arrayOf("History", "היסטוריה", "Historial", "История"),
    "Réglages" to arrayOf("Settings", "הגדרות", "Ajustes", "Настройки"),
    "Retour" to arrayOf("Back", "חזרה", "Volver", "Назад"),
    "Une nouvelle lettre publiée !" to arrayOf("A new letter has been published!", "מכתב חדש פורסם!", "¡Se ha publicado una carta nueva!", "Опубликовано новое письмо!"),
    "Touchez « Télécharger » pour les ajouter." to arrayOf("Tap “Download” to add them.", "הקישו „הורדה” כדי להוסיף אותם.", "Toque «Descargar» para añadirlas.", "Нажмите «Скачать», чтобы добавить их."),
    "Télécharger" to arrayOf("Download", "הורדה", "Descargar", "Скачать"),
    "Retrouver une lettre" to arrayOf("Find a letter", "למצוא מכתב", "Encontrar una carta", "Найти письмо"),
    "Par thème, mot-clé ou numéro de lettre." to arrayOf("By theme, keyword or letter number.", "לפי נושא, מילת מפתח או מספר מכתב.", "Por tema, palabra clave o número de carta.", "По теме, ключевому слову или номеру письма."),
    "Mot-clé ou numéro de lettre…" to arrayOf("Keyword or letter number…", "מילת מפתח או מספר מכתב…", "Palabra clave o número de carta…", "Ключевое слово или номер письма…"),
    "Effacer" to arrayOf("Clear", "ניקוי", "Borrar", "Очистить"),
    "Aucune lettre trouvée" to arrayOf("No letter found", "לא נמצא מכתב", "No se encontró ninguna carta", "Письмо не найдено"),
    "1 lettre trouvée" to arrayOf("1 letter found", "נמצא מכתב אחד", "1 carta encontrada", "Найдено 1 письмо"),
    "La recherche par mot-clé porte sur les lettres enregistrées sur le téléphone. Télécharge la collection ci-dessus pour chercher dans toutes les lettres." to arrayOf("Keyword search covers the letters saved on the phone. Download the collection above to search all the letters.", "החיפוש לפי מילת מפתח כולל את המכתבים השמורים בטלפון. הורידו את האוסף למעלה כדי לחפש בכל המכתבים.", "La búsqueda por palabra clave abarca las cartas guardadas en el teléfono. Descargue la colección de arriba para buscar en todas las cartas.", "Поиск по ключевому слову охватывает письма, сохранённые на телефоне. Скачайте коллекцию выше, чтобы искать по всем письмам."),
    "Consultables hors connexion" to arrayOf("Available offline", "זמין ללא חיבור", "Disponibles sin conexión", "Доступны без интернета"),
    "Mettre en pause" to arrayOf("Pause", "השהיה", "Pausa", "Пауза"),
    "Télécharger toute la collection" to arrayOf("Download the whole collection", "הורדת כל האוסף", "Descargar toda la colección", "Скачать всю коллекцию"),
    "Reprendre le téléchargement" to arrayOf("Resume download", "המשך ההורדה", "Reanudar la descarga", "Продолжить загрузку"),
    "Une seule fois (quelques minutes, Wi-Fi conseillé). Ensuite tout fonctionne hors ligne." to arrayOf("Only once (a few minutes, Wi-Fi recommended). After that everything works offline.", "פעם אחת בלבד (כמה דקות, מומלץ Wi-Fi). אחר כך הכול עובד ללא חיבור.", "Solo una vez (unos minutos, se recomienda Wi-Fi). Después todo funciona sin conexión.", "Только один раз (несколько минут, лучше по Wi-Fi). Потом всё работает без интернета."),
    "Date non indiquée dans la source" to arrayOf("Date not given in the source", "התאריך אינו מצוין במקור", "Fecha no indicada en la fuente", "Дата в источнике не указана"),
    "Lire la lettre  →" to arrayOf("Read the letter  →", "לקריאת המכתב  ←", "Leer la carta  →", "Читать письмо  →"),
    "Écrire au Ohel du Rabbi" to arrayOf("Write to the Rebbe's Ohel", "לכתוב לאוהל של הרבי", "Escribir al Ohel del Rebe", "Написать на Оѓель Ребе"),
    "Guérison" to arrayOf("Healing", "רפואה", "Curación", "Исцеление"),
    "Santé" to arrayOf("Health", "בריאות", "Salud", "Здоровье"),
    "Parnassa" to arrayOf("Parnassa", "פרנסה", "Parnasá", "Парноса"),
    "Bitachon" to arrayOf("Bitachon", "ביטחון", "Bitajón", "Битахон"),
    "Joie" to arrayOf("Joy", "שמחה", "Alegría", "Радость"),
    "Famille" to arrayOf("Family", "משפחה", "Familia", "Семья"),
    "Mariage" to arrayOf("Marriage", "שידוכים ונישואין", "Matrimonio", "Брак"),
    "Éducation" to arrayOf("Education", "חינוך", "Educación", "Воспитание"),
    "Étude de la Torah" to arrayOf("Torah study", "לימוד תורה", "Estudio de la Torá", "Изучение Торы"),
    "Mezouzot & Tefilines" to arrayOf("Mezuzot & Tefillin", "מזוזות ותפילין", "Mezuzot y Tefilín", "Мезузы и тфилин"),
    "Tsedaka" to arrayOf("Tzedakah", "צדקה", "Tsedaká", "Цдака"),
    "Inquiétude" to arrayOf("Worry", "דאגה", "Preocupación", "Тревога"),
    "Tsedaka du Ohel" to arrayOf("Ohel Tzedakah", "צדקה לאוהל", "Tsedaká del Ohel", "Цдака для Оѓеля"),
    "Touchez la boîte pour donner au Ohel du Rabbi" to arrayOf("Tap the box to give to the Rebbe's Ohel", "הקישו על הקופה כדי לתרום לאוהל של הרבי", "Toque la caja para donar al Ohel del Rebe", "Коснитесь копилки, чтобы пожертвовать Оѓелю Ребе"),
    "Le don se fait sur le site officiel du Ohel (ohelchabad.org)." to arrayOf("Donations are made on the Ohel's official website (ohelchabad.org).", "התרומה נעשית באתר הרשמי של האוהל (ohelchabad.org).", "La donación se hace en el sitio oficial del Ohel (ohelchabad.org).", "Пожертвование делается на официальном сайте Оѓеля (ohelchabad.org)."),
    "COMPLÉMENTS" to arrayOf("SUPPLEMENTS", "השלמות", "COMPLEMENTOS", "ДОПОЛНЕНИЯ"),
    "Préparation…" to arrayOf("Preparing…", "בהכנה…", "Preparando…", "Подготовка…"),
    "Pause" to arrayOf("Pause", "השהיה", "Pausa", "Пауза"),
    "Reprendre" to arrayOf("Resume", "המשך", "Reanudar", "Продолжить"),
    "Écouter la lettre" to arrayOf("Listen to the letter", "להאזין למכתב", "Escuchar la carta", "Слушать письмо"),
    "Je te lis la lettre" to arrayOf("I'll read you the letter", "אני קורא לך את המכתב", "Te leo la carta", "Я прочту тебе письмо"),
    "Arrêter" to arrayOf("Stop", "עצירה", "Detener", "Стоп"),
    "Préparation de la voix Aurore…" to arrayOf("Preparing the Aurore voice…", "מכין את הקול „אורור”…", "Preparando la voz Aurore…", "Подготовка голоса Aurore…"),
    "RÉFÉRENCE" to arrayOf("REFERENCE", "מקור", "REFERENCIA", "ИСТОЧНИК"),
    "Partager" to arrayOf("Share", "שיתוף", "Compartir", "Поделиться"),
    "Partager la lettre" to arrayOf("Share the letter", "שיתוף המכתב", "Compartir la carta", "Поделиться письмом"),
    "Traduction : koulam.app" to arrayOf("Translation: koulam.app", "תרגום: koulam.app", "Traducción francesa: koulam.app", "Французский перевод: koulam.app"),
    "Retirer des favoris" to arrayOf("Remove from favorites", "הסרה מהמועדפים", "Quitar de favoritos", "Убрать из избранного"),
    "Ajouter aux favoris" to arrayOf("Add to favorites", "הוספה למועדפים", "Añadir a favoritos", "В избранное"),
    "Le compteur des lettres" to arrayOf("The letter counter", "מונה המכתבים", "El contador de cartas", "Счётчик писем"),
    "LETTRE N°" to arrayOf("LETTER NO.", "מכתב מס׳", "CARTA N.º", "ПИСЬМО №"),
    "Les lettres défilent…" to arrayOf("The letters are rolling…", "המכתבים מתחלפים…", "Las cartas van pasando…", "Письма сменяются…"),
    "Lancer le compteur" to arrayOf("Start the counter", "הפעלת המונה", "Iniciar el contador", "Запустить счётчик"),
    "Il n'y a rien en dehors de Lui.\nC'est Lui qui dirige tout, même ce compteur." to arrayOf("There is nothing besides Him.\nHe guides everything, even this counter.", "אין עוד מלבדו.\nהוא מנהיג הכול, גם את המונה הזה.", "No hay nada fuera de Él.\nÉl lo dirige todo, incluso este contador.", "Нет ничего, кроме Него.\nОн управляет всем, даже этим счётчиком."),
    "Lire la lettre" to arrayOf("Read the letter", "לקריאת המכתב", "Leer la carta", "Читать письмо"),
    "Le compteur s'arrête sur une vraie lettre, avec son numéro, sa date et son texte intégral. Sans connexion, il choisit parmi les lettres déjà enregistrées sur le téléphone." to arrayOf("The counter stops on a real letter, with its number, date and full text. Offline, it chooses among the letters already saved on the phone.", "המונה נעצר על מכתב אמיתי, עם המספר, התאריך והטקסט המלא. ללא חיבור, הוא בוחר מבין המכתבים השמורים בטלפון.", "El contador se detiene en una carta real, con su número, su fecha y su texto completo. Sin conexión, elige entre las cartas ya guardadas en el teléfono.", "Счётчик останавливается на настоящем письме — с номером, датой и полным текстом. Без интернета он выбирает из писем, уже сохранённых на телефоне."),
    "Mes lettres favorites" to arrayOf("My favorite letters", "המכתבים המועדפים שלי", "Mis cartas favoritas", "Мои избранные письма"),
    "Aucune lettre favorite pour le moment.\nOuvre une lettre et touche le cœur pour la garder ici." to arrayOf("No favorite letters yet.\nOpen a letter and tap the heart to keep it here.", "אין עדיין מכתבים מועדפים.\nפתחו מכתב והקישו על הלב כדי לשמור אותו כאן.", "Todavía no hay cartas favoritas.\nAbra una carta y toque el corazón para guardarla aquí.", "Избранных писем пока нет.\nОткройте письмо и коснитесь сердечка, чтобы сохранить его здесь."),
    "Lettres consultées" to arrayOf("Letters read", "מכתבים שנקראו", "Cartas leídas", "Прочитанные письма"),
    "Les lettres que tu ouvres apparaîtront ici." to arrayOf("The letters you open will appear here.", "המכתבים שתפתחו יופיעו כאן.", "Las cartas que abra aparecerán aquí.", "Здесь появятся письма, которые вы откроете."),
    "Effacer l'historique ?" to arrayOf("Clear the history?", "למחוק את ההיסטוריה?", "¿Borrar el historial?", "Очистить историю?"),
    "Les favoris ne seront pas touchés." to arrayOf("Favorites will not be affected.", "המועדפים לא יימחקו.", "Los favoritos no se tocarán.", "Избранное не будет затронуто."),
    "Annuler" to arrayOf("Cancel", "ביטול", "Cancelar", "Отмена"),
    "Demande de bénédiction" to arrayOf("Request for a blessing", "בקשת ברכה", "Pedido de bendición", "Просьба о благословении"),
    "Envoyer une lettre au Ohel du Rabbi" to arrayOf("Send a letter to the Rebbe's Ohel", "לשלוח מכתב לאוהל של הרבי", "Enviar una carta al Ohel del Rebe", "Отправить письмо на Оѓель Ребе"),
    "Lettre au Ohel" to arrayOf("Letter to the Ohel", "מכתב לאוהל", "Carta al Ohel", "Письмо на Оѓель"),
    "Les lettres envoyées à Ohel Chabad Lubavitch sont déposées au Ohel du Rabbi peu après leur réception. Indique le nom et le nom de la mère de chaque personne (de préférence le nom juif). La lettre peut être écrite en n'importe quelle langue." to arrayOf("Letters sent to Ohel Chabad Lubavitch are placed at the Rebbe's Ohel shortly after they arrive. Give the name and the mother's name of each person (preferably the Hebrew name). The letter may be written in any language.", "מכתבים הנשלחים לאוהל חב״ד ליובאוויטש מונחים באוהל של הרבי זמן קצר לאחר קבלתם. ציינו את השם ואת שם האם של כל אדם (עדיף השם העברי). אפשר לכתוב בכל שפה.", "Las cartas enviadas a Ohel Chabad Lubavitch se depositan en el Ohel del Rebe poco después de recibirse. Indique el nombre y el nombre de la madre de cada persona (de preferencia el nombre hebreo). La carta puede escribirse en cualquier idioma.", "Письма, отправленные в Ohel Chabad Lubavitch, кладут на Оѓель Ребе вскоре после получения. Укажите имя и имя матери каждого человека (лучше еврейское имя). Письмо можно написать на любом языке."),
    "Pour qui ?" to arrayOf("For whom?", "עבור מי?", "¿Para quién?", "Для кого?"),
    "Prénom" to arrayOf("First name", "שם פרטי", "Nombre", "Имя"),
    "Nom de la mère" to arrayOf("Mother's name", "שם האם", "Nombre de la madre", "Имя матери"),
    "Retirer" to arrayOf("Remove", "הסרה", "Quitar", "Убрать"),
    "Ajouter une personne" to arrayOf("Add a person", "הוספת אדם", "Añadir una persona", "Добавить человека"),
    "Laisser vide si la demande concerne seulement le signataire." to arrayOf("Leave empty if the request is only for the signer.", "השאירו ריק אם הבקשה היא רק עבור הכותב.", "Dejar vacío si el pedido es solo para quien firma.", "Оставьте пустым, если просьба только за подписавшего."),
    "Ta demande" to arrayOf("Your request", "הבקשה שלך", "Su pedido", "Ваша просьба"),
    "Ex. une bénédiction pour la guérison, la Parnassa, la réussite…" to arrayOf("E.g. a blessing for healing, Parnassa, success…", "למשל ברכה לרפואה, לפרנסה, להצלחה…", "Por ej. una bendición para la curación, la Parnasá, el éxito…", "Например, благословение на исцеление, парносу, успех…"),
    "Bonne résolution / mitsva ajoutée (facultatif)" to arrayOf("Good resolution / added mitzvah (optional)", "החלטה טובה / מצווה נוספת (לא חובה)", "Buena resolución / mitzvá añadida (opcional)", "Доброе решение / добавленная мицва (по желанию)"),
    "Signataire" to arrayOf("Signer", "הכותב", "Firmante", "Подписавший"),
    "Ton prénom" to arrayOf("Your first name", "השם הפרטי שלך", "Su nombre", "Ваше имя"),
    "Nom de ta mère" to arrayOf("Your mother's name", "שם האם שלך", "Nombre de su madre", "Имя вашей матери"),
    "Il est de coutume de donner la tsedaka avant d'écrire au Rabbi." to arrayOf("It is customary to give tzedakah before writing to the Rebbe.", "נהוג לתת צדקה לפני שכותבים לרבי.", "Es costumbre dar tsedaká antes de escribir al Rebe.", "Принято давать цдаку перед тем, как писать Ребе."),
    "Faire un don au Ohel" to arrayOf("Donate to the Ohel", "תרומה לאוהל", "Donar al Ohel", "Пожертвовать Оѓелю"),
    "Remplis ta demande, ton prénom et le nom de ta mère." to arrayOf("Fill in your request, your first name and your mother's name.", "מלאו את הבקשה, את שמכם הפרטי ואת שם האם.", "Complete su pedido, su nombre y el nombre de su madre.", "Заполните просьбу, своё имя и имя матери."),
    "Ta messagerie s'ouvre avec la lettre prête : vérifie-la puis appuie sur Envoyer." to arrayOf("Your email app opens with the letter ready: check it, then tap Send.", "תוכנת הדואר נפתחת עם המכתב מוכן: בדקו אותו ולחצו על „שליחה”.", "Su correo se abre con la carta lista: revísela y pulse Enviar.", "Откроется ваша почта с готовым письмом: проверьте его и нажмите «Отправить»."),
    "Autres moyens d'envoi" to arrayOf("Other ways to send", "דרכים נוספות לשליחה", "Otras formas de envío", "Другие способы отправки"),
    "Formulaire en ligne Ohel Chabad" to arrayOf("Ohel Chabad online form", "הטופס המקוון של אוהל חב״ד", "Formulario en línea de Ohel Chabad", "Онлайн-форма Ohel Chabad"),
    "Comment écrire une lettre (ohelchabad.org)" to arrayOf("How to write a letter (ohelchabad.org)", "איך כותבים מכתב (ohelchabad.org)", "Cómo escribir una carta (ohelchabad.org)", "Как написать письмо (ohelchabad.org)"),
    "Envoyer la lettre au Ohel" to arrayOf("Send the letter to the Ohel", "שליחת המכתב לאוהל", "Enviar la carta al Ohel", "Отправить письмо на Оѓель"),
    "Les lettres du Rabbi de Loubavitch en français" to arrayOf("The letters of the Lubavitcher Rebbe, in French", "מכתבי הרבי מליובאוויטש בצרפתית", "Las cartas del Rebe de Lubavitch, en francés", "Письма Любавичского Ребе на французском"),
    "Bienvenue" to arrayOf("Welcome", "ברוכים הבאים", "Bienvenido", "Добро пожаловать"),
    "Pour entrer dans l'application, indique ton prénom et ton adresse e-mail." to arrayOf("To enter the app, give your first name and your email address.", "כדי להיכנס לאפליקציה, כתבו את שמכם הפרטי ואת כתובת הדוא״ל.", "Para entrar en la aplicación, indique su nombre y su correo electrónico.", "Чтобы войти в приложение, укажите своё имя и адрес эл. почты."),
    "Adresse e-mail" to arrayOf("Email address", "כתובת דוא״ל", "Correo electrónico", "Адрес эл. почты"),
    "Adresse e-mail invalide" to arrayOf("Invalid email address", "כתובת דוא״ל לא תקינה", "Correo electrónico no válido", "Неверный адрес эл. почты"),
    "Je souhaite être prévenu(e) par e-mail des nouvelles lettres et des mises à jour." to arrayOf("I would like to be told by email about new letters and updates.", "אני רוצה לקבל בדוא״ל הודעות על מכתבים חדשים ועדכונים.", "Deseo recibir por correo avisos de cartas nuevas y actualizaciones.", "Я хочу получать по почте сообщения о новых письмах и обновлениях."),
    "Entrer" to arrayOf("Enter", "כניסה", "Entrar", "Войти"),
    "Ton prénom et ton e-mail sont transmis à l'éditeur de l'application, uniquement pour te tenir informé(e) si tu as coché la case. Ils ne sont ni vendus ni partagés. Tu peux demander leur suppression à tout moment (bouton WhatsApp dans les réglages)." to arrayOf("Your first name and email are sent to the app's publisher, only to keep you informed if you ticked the box. They are neither sold nor shared. You can ask for them to be deleted at any time (WhatsApp button in Settings).", "השם והדוא״ל שלך נשלחים למפרסם האפליקציה, רק כדי לעדכן אותך אם סימנת את התיבה. הם אינם נמכרים ואינם משותפים. אפשר לבקש את מחיקתם בכל עת (כפתור WhatsApp בהגדרות).", "Su nombre y su correo se envían al editor de la aplicación, solo para informarle si marcó la casilla. No se venden ni se comparten. Puede pedir su eliminación en cualquier momento (botón de WhatsApp en Ajustes).", "Ваше имя и адрес почты передаются издателю приложения только для того, чтобы сообщать вам новости, если вы отметили флажок. Они не продаются и не передаются. Вы можете в любой момент попросить их удалить (кнопка WhatsApp в настройках)."),
    "Lecture" to arrayOf("Reading", "קריאה", "Lectura", "Чтение"),
    "Bouton « Écouter la lettre »" to arrayOf("“Listen to the letter” button", "כפתור „להאזין למכתב”", "Botón «Escuchar la carta»", "Кнопка «Слушать письмо»"),
    "Lecture des lettres à voix haute." to arrayOf("Read the letters aloud.", "הקראת המכתבים בקול.", "Lectura de las cartas en voz alta.", "Чтение писем вслух."),
    "Voix Aurore" to arrayOf("Aurore voice", "הקול „אורור”", "Voz Aurore", "Голос Aurore"),
    "Voix française naturelle (Internet la première fois, puis gardée sur le téléphone). Désactivée : voix du téléphone." to arrayOf("Natural French voice (Internet the first time, then kept on the phone). Off: the phone's voice.", "קול צרפתי טבעי (אינטרנט בפעם הראשונה, ואז נשמר בטלפון). כבוי: הקול של הטלפון.", "Voz francesa natural (Internet la primera vez, luego se guarda en el teléfono). Desactivada: la voz del teléfono.", "Естественный французский голос (интернет в первый раз, затем хранится на телефоне). Выключено: голос телефона."),
    "Essai en cours…" to arrayOf("Testing…", "בבדיקה…", "Probando…", "Проверка…"),
    "Tester la voix Aurore" to arrayOf("Test the Aurore voice", "לבדוק את הקול „אורור”", "Probar la voz Aurore", "Проверить голос Aurore"),
    "Ceci est un exemple de texte à cette taille." to arrayOf("This is a sample of text at this size.", "זוהי דוגמה לטקסט בגודל הזה.", "Este es un ejemplo de texto con este tamaño.", "Это пример текста такого размера."),
    "Alertes" to arrayOf("Alerts", "התראות", "Alertas", "Оповещения"),
    "Nouvelles lettres" to arrayOf("New letters", "מכתבים חדשים", "Cartas nuevas", "Новые письма"),
    "Être prévenu(e) quand de nouvelles lettres sont publiées." to arrayOf("Be notified when new letters are published.", "לקבל הודעה כשמתפרסמים מכתבים חדשים.", "Recibir un aviso cuando se publiquen cartas nuevas.", "Получать уведомление о публикации новых писем."),
    "Mon profil" to arrayOf("My profile", "הפרופיל שלי", "Mi perfil", "Мой профиль"),
    "Recevoir les nouvelles par e-mail" to arrayOf("Receive news by email", "לקבל עדכונים בדוא״ל", "Recibir novedades por correo", "Получать новости по почте"),
    "Enregistrer" to arrayOf("Save", "שמירה", "Guardar", "Сохранить"),
    "Nous contacter" to arrayOf("Contact us", "צור קשר", "Contáctenos", "Связаться с нами"),
    "Les numéros WhatsApp seront ajoutés prochainement." to arrayOf("WhatsApp numbers will be added soon.", "מספרי ה-WhatsApp יתווספו בקרוב.", "Los números de WhatsApp se añadirán pronto.", "Номера WhatsApp скоро будут добавлены."),
    "Partager l'application" to arrayOf("Share the app", "שיתוף האפליקציה", "Compartir la aplicación", "Поделиться приложением"),
    "Le lien de téléchargement sera ajouté prochainement." to arrayOf("The download link will be added soon.", "קישור ההורדה יתווסף בקרוב.", "El enlace de descarga se añadirá pronto.", "Ссылка для скачивания скоро будет добавлена."),
    "À propos" to arrayOf("About", "אודות", "Acerca de", "О приложении"),
    "Les lettres du Rabbi de Loubavitch en français." to arrayOf("The letters of the Lubavitcher Rebbe, in French.", "מכתבי הרבי מליובאוויטש בצרפתית.", "Las cartas del Rebe de Lubavitch, en francés.", "Письма Любавичского Ребе на французском."),
    "Traductions : koulam.app" to arrayOf("Translations: koulam.app", "תרגומים: koulam.app", "Traducciones: koulam.app", "Переводы: koulam.app"),
    "Langue" to arrayOf("Language", "שפה", "Idioma", "Язык"),
    "Traduction automatique en cours…" to arrayOf("Automatic translation in progress…", "תרגום אוטומטי בתהליך…", "Traducción automática en curso…", "Идёт автоматический перевод…"),
)

private val TT: Map<String, Array<String>> = mapOf(
    "{0} lettre(s)" to arrayOf("{0} letter(s)", "{0} מכתבים", "{0} carta(s)", "Писем: {0}"),
    "LETTRE N°{0}" to arrayOf("LETTER NO. {0}", "מכתב מס׳ {0}", "CARTA N.º {0}", "ПИСЬМО № {0}"),
    "{0} nouvelles lettres publiées !" to arrayOf("{0} new letters published!", "פורסמו {0} מכתבים חדשים!", "¡Se publicaron {0} cartas nuevas!", "Опубликовано новых писем: {0}!"),
    "Lettre n°{0}" to arrayOf("Letter no. {0}", "מכתב מס׳ {0}", "Carta n.º {0}", "Письмо № {0}"),
    "{0} lettres trouvées" to arrayOf("{0} letters found", "נמצאו {0} מכתבים", "{0} cartas encontradas", "Найдено писем: {0}"),
    "Recherche élargie (« {0} ») : " to arrayOf("Extended search (“{0}”): ", "חיפוש מורחב („{0}”): ", "Búsqueda ampliada («{0}»): ", "Расширенный поиск («{0}»): "),
    "Affichage des {0} premières, par ordre de numéro." to arrayOf("Showing the first {0}, in number order.", "מוצגים {0} הראשונים, לפי מספר.", "Se muestran las {0} primeras, por número.", "Показаны первые {0}, по номеру."),
    "{0} lettres disponibles" to arrayOf("{0} letters available", "{0} מכתבים זמינים", "{0} cartas disponibles", "Доступно писем: {0}"),
    "{0} / {1} pages téléchargées" to arrayOf("{0} / {1} pages downloaded", "{0} / {1} עמודים הורדו", "{0} / {1} páginas descargadas", "Скачано страниц: {0} / {1}"),
    "Téléchargement page {0} / {1}… (l'application doit rester ouverte)" to arrayOf("Downloading page {0} / {1}… (keep the app open)", "מוריד עמוד {0} / {1}… (השאירו את האפליקציה פתוחה)", "Descargando página {0} / {1}… (mantenga la aplicación abierta)", "Загрузка страницы {0} / {1}… (не закрывайте приложение)"),
    "Touchez le compteur : il choisit une lettre parmi les {0}." to arrayOf("Tap the counter: it chooses a letter among the {0}.", "הקישו על המונה: הוא בוחר מכתב מבין {0}.", "Toque el contador: elige una carta entre las {0}.", "Коснитесь счётчика: он выберет письмо из {0}."),
    "Taille du texte des lettres : {0}" to arrayOf("Letter text size: {0}", "גודל הטקסט של המכתבים: {0}", "Tamaño del texto de las cartas: {0}", "Размер текста писем: {0}"),
)
