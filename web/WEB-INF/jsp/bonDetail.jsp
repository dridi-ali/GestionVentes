<%@ page contentType="text/html;charset=UTF-8" import="beans.*, util.Securite" %>
<jsp:useBean id="bon" class="beans.BonLivraison" scope="request" />
<% Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>BL <%= Securite.echapper(bon.getNumero())%></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="bons">Liste des BL</a>
                    <h1>Bon de livraison <span class="code"><%= Securite.echapper(bon.getNumero())%></span></h1>
                </div>
            </div>

            <dl class="faits">
                <div><dt>Date</dt><dd><jsp:getProperty name="bon" property="dateBl" /></dd></div>
                <div><dt>Client</dt><dd><%= Securite.echapper(bon.getNomClient())%></dd></div>
                <div><dt>Commande</dt><dd>
                        <% if (u.aAcces("COMMERCIAL", "MAGASINIER")) {%>
                        <a class="code" href="commandes?action=detail&id=<%= bon.getIdCommande()%>"><%= Securite.echapper(bon.getNumeroCommande())%></a>
                        <% } else {%>
                        <span class="code"><%= Securite.echapper(bon.getNumeroCommande())%></span>
                        <% }%></dd></div>
                <div><dt>Statut</dt><dd><span class="statut <%= Securite.echapper(bon.getStatut()).toLowerCase()%>"><%= Securite.echapper(bon.getStatut())%></span></dd></div>
            </dl>

            <div class="tableau">
                <table>
                    <tr><th>Référence</th><th>Désignation</th><th class="num">Quantité livrée</th></tr>
                            <% for (LigneBL l : bon.getLignes()) {%>
                    <tr>
                        <td><span class="code"><%= Securite.echapper(l.getReference())%></span></td>
                        <td class="fort"><%= Securite.echapper(l.getDesignation())%></td>
                        <td class="num"><%= l.getQuantiteLivree()%></td>
                    </tr>
                    <% }%>
                </table>
            </div>
            <dl class="totaux">
                <dt class="total">Total quantité livrée</dt><dd class="total"><jsp:getProperty name="bon" property="totalQuantite" /></dd>
            </dl>
        </main>
    </body>
</html>
