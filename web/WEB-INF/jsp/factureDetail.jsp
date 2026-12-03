<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.*, util.Securite" %>
<jsp:useBean id="facture" class="beans.Facture" scope="request" />
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    String st = facture.getStatut();
    boolean peutAnnuler = u.aAcces("COMPTABLE") && "NON_REGLEE".equals(st)
            && facture.getMontantRegle().signum() == 0;
    boolean peutRegler = u.aAcces("COMPTABLE")
            && ("NON_REGLEE".equals(st) || "PARTIELLEMENT_REGLEE".equals(st))
            && facture.getResteAPayer().signum() > 0;
    List<Reglement> reglements = (List<Reglement>) request.getAttribute("reglements");
    Map<String, String> saisies = (Map<String, String>) request.getAttribute("saisies");
    String sDate = (saisies != null && saisies.get("date") != null && !saisies.get("date").isEmpty())
            ? saisies.get("date") : java.time.LocalDate.now().toString();
    String sMontant = (saisies != null && saisies.get("montant") != null) ? saisies.get("montant") : "";
    String sMode = (saisies != null && saisies.get("mode") != null) ? saisies.get("mode") : "";
    String sRef = (saisies != null && saisies.get("reference") != null) ? saisies.get("reference") : "";
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Facture <%= Securite.echapper(facture.getNumero())%></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="factures">Liste des factures</a>
                    <h1>Facture <span class="code"><%= Securite.echapper(facture.getNumero())%></span></h1>
                </div>
                <% if (peutAnnuler) {%>
                <div class="actions">
                    <form method="POST" action="factures" style="display:inline"
                          onsubmit="return confirm('Annuler cette facture ?');">
                        <input type="hidden" name="action" value="annuler">
                        <input type="hidden" name="id" value="<%= facture.getIdFacture()%>">
                        <input type="submit" value="Annuler la facture" class="danger">
                    </form>
                </div>
                <% }%>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <dl class="faits">
                <div><dt>Client</dt><dd><%= Securite.echapper(facture.getNomClient())%></dd></div>
                <div><dt>Date</dt><dd><jsp:getProperty name="facture" property="dateFacture" /></dd></div>
                <div><dt>Statut</dt><dd><span class="statut <%= st.toLowerCase()%>"><%= facture.getStatutLibelle()%></span></dd></div>
            </dl>

            <div class="tableau">
                <table>
                    <tr><th>BL</th><th>Référence</th><th>Désignation</th><th class="num">Quantité</th><th class="num">Prix unitaire HT</th>
                        <th class="num">TVA %</th><th class="num">Montant HT</th><th class="num">Montant TTC</th></tr>
                            <% for (LigneFacture l : facture.getLignes()) {%>
                    <tr>
                        <td><a class="code" href="bons?action=detail&id=<%= l.getIdBl()%>"><%= Securite.echapper(l.getNumeroBl())%></a></td>
                        <td><span class="code"><%= Securite.echapper(l.getReference())%></span></td>
                        <td class="fort"><%= Securite.echapper(l.getDesignation())%></td>
                        <td class="num"><%= l.getQuantiteFacturee()%></td>
                        <td class="num"><%= l.getPrixUnitaireHt().toPlainString()%></td>
                        <td class="num"><%= l.getTauxTva().toPlainString()%></td>
                        <td class="num"><%= l.getMontantHt().toPlainString()%></td>
                        <td class="num"><%= l.getMontantTtc().toPlainString()%></td>
                    </tr>
                    <% }%>
                </table>
            </div>

            <dl class="totaux">
                <dt>Total HT</dt><dd><jsp:getProperty name="facture" property="montantHt" /></dd>
                <dt>TVA</dt><dd><jsp:getProperty name="facture" property="montantTva" /></dd>
                <dt class="total">Total TTC</dt><dd class="total"><jsp:getProperty name="facture" property="montantTtc" /></dd>
                <dt>Déjà réglé</dt><dd><jsp:getProperty name="facture" property="montantRegle" /></dd>
                <dt>Reste à payer</dt><dd><b><%= "ANNULEE".equals(st) ? "-" : facture.getResteAPayer().toPlainString()%></b></dd>
            </dl>

            <% if (reglements != null && !reglements.isEmpty()) { %>
            <h3>Règlements</h3>
            <div class="tableau">
                <table>
                    <tr><th>Date</th><th>Mode</th><th>Référence</th><th class="num">Montant</th></tr>
                            <% for (Reglement r : reglements) {%>
                    <tr>
                        <td><%= r.getDateReglement()%></td>
                        <td><%= Securite.echapper(r.getModeLibelle())%></td>
                        <td><%= Securite.echapper(r.getReference())%></td>
                        <td class="num"><%= r.getMontant().toPlainString()%></td>
                    </tr>
                    <% } %>
                </table>
            </div>
            <% } %>

            <% if (peutRegler) {%>
            <div class="panneau">
                <h3>Enregistrer un règlement</h3>
                <form method="POST" action="reglements" class="filtres nu">
                    <input type="hidden" name="idFacture" value="<%= facture.getIdFacture()%>">
                    <label class="champ etroit"><span>Date</span>
                        <input type="date" name="dateReglement" required
                               min="<%= facture.getDateFacture()%>" max="<%= java.time.LocalDate.now()%>"
                               value="<%= Securite.echapper(sDate)%>"></label>
                    <label class="champ"><span>Montant <span class="aide">(reste : <%= facture.getResteAPayer().toPlainString()%>)</span></span>
                        <input type="number" name="montant" required min="0.001" step="0.001"
                               max="<%= facture.getResteAPayer().toPlainString()%>"
                               value="<%= Securite.echapper(sMontant)%>"></label>
                    <label class="champ"><span>Mode</span>
                        <select name="mode" required>
                            <option value="">-- choisir --</option>
                            <% for (String m : Reglement.MODES) {%>
                            <option value="<%= m%>" <%= m.equals(sMode) ? "selected" : ""%>><%= Reglement.libelle(m)%></option>
                            <% }%>
                        </select></label>
                    <label class="champ"><span>Référence <span class="aide">(optionnelle)</span></span>
                        <input type="text" name="reference" maxlength="50" value="<%= Securite.echapper(sRef)%>"></label>
                    <div class="boutons"><input type="submit" value="Enregistrer le règlement"></div>
                </form>
            </div>
            <% } %>
        </main>
    </body>
</html>
