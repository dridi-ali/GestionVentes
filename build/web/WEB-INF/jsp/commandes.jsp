<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, beans.Commande, beans.Client, beans.Utilisateur, util.Securite" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean peutModifier = u.aAcces("COMMERCIAL");
    String fClient = request.getParameter("client") == null ? "" : request.getParameter("client");
    String fDu = request.getParameter("du") == null ? "" : request.getParameter("du");
    String fAu = request.getParameter("au") == null ? "" : request.getParameter("au");
    String fStatut = request.getParameter("statut") == null ? "" : request.getParameter("statut");
    String[] statuts = {"BROUILLON", "VALIDEE", "PARTIELLEMENT_LIVREE", "LIVREE", "ANNULEE"};
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
%>
<html>
    <head>
        <title>Commandes</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Commandes</h2>
        <a href="accueil">Accueil</a>
        <% if (peutModifier) { %> | <a href="commandes?action=nouveau">+ Nouvelle commande</a><% } %>

        <form method="GET" action="commandes">
            Client :
            <select name="client">
                <option value="">Tous</option>
                <% for (Client c : clients) {%>
                <option value="<%= c.getIdClient()%>" <%= String.valueOf(c.getIdClient()).equals(fClient) ? "selected" : ""%>>
                    <%= Securite.echapper(c.getRaisonSociale())%></option>
                    <% }%>
            </select>
            Du : <input type="date" name="du" value="<%= Securite.echapper(fDu)%>">
            Au : <input type="date" name="au" value="<%= Securite.echapper(fAu)%>">
            Statut :
            <select name="statut">
                <option value="">Tous</option>
                <% for (String s : statuts) {%>
                <option value="<%= s%>" <%= s.equals(fStatut) ? "selected" : ""%>><%= s.replace('_', ' ')%></option>
                <% } %>
            </select>
            <input type="submit" value="Filtrer">
            <a href="commandes">Réinitialiser</a>
        </form>

        <table>
            <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th>
                <th>Total HT</th><th>TVA</th><th>Total TTC</th></tr>
                    <% for (Commande c : commandes) {%>
            <tr>
                <td><a href="commandes?action=detail&id=<%= c.getIdCommande()%>"><%= Securite.echapper(c.getNumero())%></a></td>
                <td><%= c.getDateCommande()%></td>
                <td><%= Securite.echapper(c.getNomClient())%></td>
                <td><%= c.getStatutLibelle()%></td>
                <td><%= c.getTotalHt().toPlainString()%></td>
                <td><%= c.getTotalTva().toPlainString()%></td>
                <td><%= c.getTotalTtc().toPlainString()%></td>
            </tr>
            <% }%>
        </table>
    </body>
</html>