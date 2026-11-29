<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.BonLivraison, util.Securite" %>
<% List<BonLivraison> bons = (List<BonLivraison>) request.getAttribute("bons"); %>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Bons de livraison</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <h1>Bons de livraison</h1>
                    <p class="sous-titre">Un bon se crée depuis une commande validée.</p>
                </div>
            </div>
            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th class="num">Quantité livrée</th><th>Statut</th></tr>
                            <% for (BonLivraison b : bons) {%>
                    <tr>
                        <td><a class="code" href="bons?action=detail&id=<%= b.getIdBl()%>"><%= Securite.echapper(b.getNumero())%></a></td>
                        <td><%= b.getDateBl()%></td>
                        <td><span class="code"><%= Securite.echapper(b.getNumeroCommande())%></span></td>
                        <td class="fort"><%= Securite.echapper(b.getNomClient())%></td>
                        <td class="num"><%= b.getTotalQuantite()%></td>
                        <td><span class="statut <%= Securite.echapper(b.getStatut()).toLowerCase()%>"><%= Securite.echapper(b.getStatut())%></span></td>
                    </tr>
                    <% }%>
                    <% if (bons.isEmpty()) { %>
                    <tr><td colspan="6" class="vide">Aucun bon de livraison pour l'instant.</td></tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
