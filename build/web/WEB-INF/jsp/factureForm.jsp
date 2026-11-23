<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, java.math.BigDecimal, beans.Client, beans.LigneFacture, util.Securite" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    Client client = (Client) request.getAttribute("client");
    Map<Integer, List<LigneFacture>> groupes = (Map<Integer, List<LigneFacture>>) request.getAttribute("groupes");
    Set<Integer> selection = (Set<Integer>) request.getAttribute("selection");
    String dateVal = request.getAttribute("dateSaisie") != null
            ? (String) request.getAttribute("dateSaisie") : java.time.LocalDate.now().toString();
%>
<html>
    <head>
        <title>Nouvelle facture</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Nouvelle facture</h2>
        <a href="accueil">Accueil</a> | <a href="factures">Liste des factures</a>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% } %>

        <h3>1. Client</h3>
        <% if (clients.isEmpty()) { %>
        <p>Aucun client n'a de livraison à facturer.</p>
        <% } else { %>
        <form method="GET" action="factures">
            <input type="hidden" name="action" value="nouveau">
            <select name="client" required>
                <option value="">-- choisir --</option>
                <% for (Client c : clients) {%>
                <option value="<%= c.getIdClient()%>"
                        <%= (client != null && client.getIdClient() == c.getIdClient()) ? "selected" : ""%>>
                    <%= Securite.echapper(c.getRaisonSociale())%></option>
                    <% } %>
            </select>
            <input type="submit" value="Afficher les livraisons à facturer">
        </form>
        <% } %>

        <% if (client != null) {%>
        <h3>2. Bons de livraison de <%= Securite.echapper(client.getRaisonSociale())%></h3>
        <% if (groupes == null || groupes.isEmpty()) { %>
        <p>Rien à facturer pour ce client.</p>
        <% } else {%>
        <form method="POST" action="factures">
            <input type="hidden" name="action" value="creer">
            <input type="hidden" name="idClient" value="<%= client.getIdClient()%>">

            <% for (Map.Entry<Integer, List<LigneFacture>> e : groupes.entrySet()) {
                    List<LigneFacture> ls = e.getValue();
                    BigDecimal totalTtc = BigDecimal.ZERO;
                    for (LigneFacture l : ls) {
                        totalTtc = totalTtc.add(l.getMontantTtc());
                    }
                    boolean coche = selection != null && selection.contains(e.getKey());
            %>
            <p>
                <label>
                    <input type="checkbox" name="bl" value="<%= e.getKey()%>" <%= coche ? "checked" : ""%>>
                    <b>BL <%= Securite.echapper(ls.get(0).getNumeroBl())%></b> du <%= ls.get(0).getDateBl()%>
                    : total TTC à facturer <%= totalTtc.toPlainString()%>
                </label>
            </p>
            <table>
                <tr><th>Référence</th><th>Désignation</th><th>Quantité à facturer</th><th>Prix unitaire HT</th>
                    <th>TVA %</th><th>Montant HT</th><th>Montant TTC</th></tr>
                        <% for (LigneFacture l : ls) {%>
                <tr>
                    <td><%= Securite.echapper(l.getReference())%></td>
                    <td><%= Securite.echapper(l.getDesignation())%></td>
                    <td><%= l.getQuantiteFacturee()%></td>
                    <td><%= l.getPrixUnitaireHt().toPlainString()%></td>
                    <td><%= l.getTauxTva().toPlainString()%></td>
                    <td><%= l.getMontantHt().toPlainString()%></td>
                    <td><%= l.getMontantTtc().toPlainString()%></td>
                </tr>
                <% } %>
            </table>
            <% }%>

            <p>
                Date de la facture :
                <input type="date" name="dateFacture" required max="<%= java.time.LocalDate.now()%>"
                       value="<%= Securite.echapper(dateVal)%>">
                <input type="submit" value="Créer la facture">
            </p>
        </form>
        <% } %>
        <% }%>
    </body>
</html>