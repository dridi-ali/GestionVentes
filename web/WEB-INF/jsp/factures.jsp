<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, beans.Facture, beans.Client, beans.Utilisateur, util.Securite" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    String fQ = request.getParameter("q") == null ? "" : request.getParameter("q");
    String fClient = request.getParameter("client") == null ? "" : request.getParameter("client");
    String fStatut = request.getParameter("statut") == null ? "" : request.getParameter("statut");
    String[] statuts = {"NON_REGLEE", "PARTIELLEMENT_REGLEE", "REGLEE", "ANNULEE"};
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
%>
<html>
    <head>
        <title>Factures</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Factures</h2>
        <a href="accueil">Accueil</a>
        <% if (u.aAcces("COMPTABLE")) { %> | <a href="factures?action=nouveau">+ Nouvelle facture</a><% }%>

        <form method="GET" action="factures">
            Numéro : <input type="text" name="q" value="<%= Securite.echapper(fQ)%>">
            Client :
            <select name="client">
                <option value="">Tous</option>
                <% for (Client c : clients) {%>
                <option value="<%= c.getIdClient()%>" <%= String.valueOf(c.getIdClient()).equals(fClient) ? "selected" : ""%>>
                    <%= Securite.echapper(c.getRaisonSociale())%></option>
                    <% } %>
            </select>
            Statut :
            <select name="statut">
                <option value="">Tous</option>
                <% for (String s : statuts) {%>
                <option value="<%= s%>" <%= s.equals(fStatut) ? "selected" : ""%>><%= s.replace('_', ' ')%></option>
                <% } %>
            </select>
            <input type="submit" value="Filtrer">
            <a href="factures">Réinitialiser</a>
        </form>

        <table>
            <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Total HT</th><th>TVA</th><th>Total TTC</th>
                <th>Réglé</th><th>Reste à payer</th><th>Statut</th></tr>
                    <% for (Facture f : factures) {%>
            <tr>
                <td><a href="factures?action=detail&id=<%= f.getIdFacture()%>"><%= Securite.echapper(f.getNumero())%></a></td>
                <td><%= f.getDateFacture()%></td>
                <td><%= Securite.echapper(f.getNomClient())%></td>
                <td><%= f.getMontantHt().toPlainString()%></td>
                <td><%= f.getMontantTva().toPlainString()%></td>
                <td><%= f.getMontantTtc().toPlainString()%></td>
                <td><%= f.getMontantRegle().toPlainString()%></td>
                <td><%= "ANNULEE".equals(f.getStatut()) ? "-" : f.getResteAPayer().toPlainString()%></td>
                <td><%= f.getStatutLibelle()%></td>
            </tr>
            <% }%>
        </table>
    </body>
</html>