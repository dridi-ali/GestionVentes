<%@ page contentType="text/html;charset=UTF-8" import="beans.*, util.Securite" %>
<jsp:useBean id="bon" class="beans.BonLivraison" scope="request" />
<% Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");%>
<html>
    <head>
        <title>BL <%= Securite.echapper(bon.getNumero())%></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Bon de livraison <%= Securite.echapper(bon.getNumero())%></h2>
        <a href="accueil">Accueil</a> | <a href="bons">Liste des BL</a>

        <p>
            <b>Date :</b> <%= bon.getDateBl()%><br>
            <b>Client :</b> <%= Securite.echapper(bon.getNomClient())%><br>
            <b>Commande :</b>
            <% if (u.aAcces("COMMERCIAL", "MAGASINIER")) {%>
            <a href="commandes?action=detail&id=<%= bon.getIdCommande()%>"><%= Securite.echapper(bon.getNumeroCommande())%></a>
            <% } else {%>
            <%= Securite.echapper(bon.getNumeroCommande())%>
            <% }%><br>
            <b>Statut :</b> <%= Securite.echapper(bon.getStatut())%>
        </p>

        <table>
            <tr><th>Référence</th><th>Désignation</th><th>Quantité livrée</th></tr>
                    <% for (LigneBL l : bon.getLignes()) {%>
            <tr>
                <td><%= Securite.echapper(l.getReference())%></td>
                <td><%= Securite.echapper(l.getDesignation())%></td>
                <td><%= l.getQuantiteLivree()%></td>
            </tr>
            <% }%>
        </table>
        <p><b>Total quantité livrée :</b> <%= bon.getTotalQuantite()%></p>
    </body>
</html>