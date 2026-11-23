<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.BonLivraison, util.Securite" %>
<% List<BonLivraison> bons = (List<BonLivraison>) request.getAttribute("bons"); %>
<html>
    <head>
        <title>Bons de livraison</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Bons de livraison</h2>
        <a href="accueil">Accueil</a>
        <table>
            <tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th>Quantité livrée</th><th>Statut</th></tr>
                    <% for (BonLivraison b : bons) {%>
            <tr>
                <td><a href="bons?action=detail&id=<%= b.getIdBl()%>"><%= Securite.echapper(b.getNumero())%></a></td>
                <td><%= b.getDateBl()%></td>
                <td><%= Securite.echapper(b.getNumeroCommande())%></td>
                <td><%= Securite.echapper(b.getNomClient())%></td>
                <td><%= b.getTotalQuantite()%></td>
                <td><%= Securite.echapper(b.getStatut())%></td>
            </tr>
            <% }%>
        </table>
    </body>
</html>