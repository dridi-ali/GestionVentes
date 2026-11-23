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
<html>
    <head>
        <title>Facture <%= Securite.echapper(facture.getNumero())%></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Facture <%= Securite.echapper(facture.getNumero())%></h2>
        <a href="accueil">Accueil</a> | <a href="factures">Liste des factures</a>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <p>
            <b>Client :</b> <%= Securite.echapper(facture.getNomClient())%><br>
            <b>Date :</b> <%= facture.getDateFacture()%><br>
            <b>Statut :</b> <%= facture.getStatutLibelle()%>
        </p>

        <table>
            <tr><th>BL</th><th>Référence</th><th>Désignation</th><th>Quantité</th><th>Prix unitaire HT</th>
                <th>TVA %</th><th>Montant HT</th><th>Montant TTC</th></tr>
                    <% for (LigneFacture l : facture.getLignes()) {%>
            <tr>
                <td><a href="bons?action=detail&id=<%= l.getIdBl()%>"><%= Securite.echapper(l.getNumeroBl())%></a></td>
                <td><%= Securite.echapper(l.getReference())%></td>
                <td><%= Securite.echapper(l.getDesignation())%></td>
                <td><%= l.getQuantiteFacturee()%></td>
                <td><%= l.getPrixUnitaireHt().toPlainString()%></td>
                <td><%= l.getTauxTva().toPlainString()%></td>
                <td><%= l.getMontantHt().toPlainString()%></td>
                <td><%= l.getMontantTtc().toPlainString()%></td>
            </tr>
            <% }%>
        </table>

        <p>
            <b>Total HT :</b> <%= facture.getMontantHt().toPlainString()%><br>
            <b>TVA :</b> <%= facture.getMontantTva().toPlainString()%><br>
            <b>Total TTC :</b> <%= facture.getMontantTtc().toPlainString()%><br>
            <b>Déjà réglé :</b> <%= facture.getMontantRegle().toPlainString()%><br>
            <b>Reste à payer :</b> <%= "ANNULEE".equals(st) ? "-" : facture.getResteAPayer().toPlainString()%>
        </p>

        <% if (reglements != null && !reglements.isEmpty()) { %>
        <h3>Règlements</h3>
        <table>
            <tr><th>Date</th><th>Mode</th><th>Référence</th><th>Montant</th></tr>
                    <% for (Reglement r : reglements) {%>
            <tr>
                <td><%= r.getDateReglement()%></td>
                <td><%= Securite.echapper(r.getModeLibelle())%></td>
                <td><%= Securite.echapper(r.getReference())%></td>
                <td><%= r.getMontant().toPlainString()%></td>
            </tr>
            <% } %>
        </table>
        <% } %>

        <% if (peutRegler) {%>
        <h3>Enregistrer un règlement</h3>
        <form method="POST" action="reglements">
            <input type="hidden" name="idFacture" value="<%= facture.getIdFacture()%>">
            Date :
            <input type="date" name="dateReglement" required
                   min="<%= facture.getDateFacture()%>" max="<%= java.time.LocalDate.now()%>"
                   value="<%= Securite.echapper(sDate)%>">
            Montant (reste : <%= facture.getResteAPayer().toPlainString()%>) :
            <input type="number" name="montant" required min="0.001" step="0.001"
                   max="<%= facture.getResteAPayer().toPlainString()%>"
                   value="<%= Securite.echapper(sMontant)%>">
            Mode :
            <select name="mode" required>
                <option value="">-- choisir --</option>
                <% for (String m : Reglement.MODES) {%>
                <option value="<%= m%>" <%= m.equals(sMode) ? "selected" : ""%>><%= Reglement.libelle(m)%></option>
                <% }%>
            </select>
            Référence (optionnelle) :
            <input type="text" name="reference" maxlength="50" value="<%= Securite.echapper(sRef)%>">
            <input type="submit" value="Enregistrer le règlement">
        </form>
        <% } %>

        <% if (peutAnnuler) {%>
        <div>
            <form method="POST" action="factures" style="display:inline"
                  onsubmit="return confirm('Annuler cette facture ?');">
                <input type="hidden" name="action" value="annuler">
                <input type="hidden" name="id" value="<%= facture.getIdFacture()%>">
                <input type="submit" value="Annuler la facture">
            </form>
        </div>
        <% }%>
    </body>
</html>