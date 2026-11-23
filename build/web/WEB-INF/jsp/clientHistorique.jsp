<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.*, util.Securite" %>
<%
    Client client = (Client) request.getAttribute("client");
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
%>
<html>
    <head>
        <title>Historique client</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Historique de <%= Securite.echapper(client.getRaisonSociale())%></h2>
        <a href="accueil">Accueil</a> | <a href="clients">Liste des clients</a>
        <p>
            Téléphone : <%= Securite.echapper(client.getTelephone())%> |
            Email : <%= Securite.echapper(client.getEmail())%> |
            Statut : <%= client.isActif() ? "Actif" : "Désactivé"%>
        </p>

        <h3>Commandes (<%= commandes.size()%>)</h3>
        <table>
            <tr><th>Numéro</th><th>Date</th><th>Statut</th><th>Total TTC</th></tr>
                    <% for (Commande c : commandes) {%>
            <tr>
                <td><a href="commandes?action=detail&id=<%= c.getIdCommande()%>"><%= Securite.echapper(c.getNumero())%></a></td>
                <td><%= c.getDateCommande()%></td>
                <td><%= c.getStatutLibelle()%></td>
                <td><%= c.getTotalTtc().toPlainString()%></td>
            </tr>
            <% }%>
        </table>

        <h3>Factures (<%= factures.size()%>)</h3>
        <table>
            <tr><th>Numéro</th><th>Date</th><th>Total TTC</th><th>Réglé</th><th>Reste à payer</th><th>Statut</th></tr>
                    <% for (Facture f : factures) {%>
            <tr>
                <td><a href="factures?action=detail&id=<%= f.getIdFacture()%>"><%= Securite.echapper(f.getNumero())%></a></td>
                <td><%= f.getDateFacture()%></td>
                <td><%= f.getMontantTtc().toPlainString()%></td>
                <td><%= f.getMontantRegle().toPlainString()%></td>
                <td><%= "ANNULEE".equals(f.getStatut()) ? "-" : f.getResteAPayer().toPlainString()%></td>
                <td><%= f.getStatutLibelle()%></td>
            </tr>
            <% }%>
        </table>
    </body>
</html>