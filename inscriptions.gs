/**
 * Liste des inscrits Iguerot Hakodech.
 * À coller dans Google Sheets : Extensions > Apps Script.
 * Puis : Déployer > Nouveau déploiement > Type « Application Web »,
 *        Exécuter en tant que : Moi — Qui a accès : Tout le monde.
 * Copier l'adresse « /exec » obtenue dans Config.kt (INSCRIPTION_URL).
 */
function doPost(e) {
  var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];
  if (sheet.getLastRow() === 0) {
    sheet.appendRow(["Date", "Prénom", "E-mail", "Accepte les nouvelles", "Version"]);
  }
  var p = e.parameter || {};
  sheet.appendRow([new Date(), p.prenom || "", p.email || "", p.consentement || "", p.version || ""]);
  return ContentService.createTextOutput("ok");
}
