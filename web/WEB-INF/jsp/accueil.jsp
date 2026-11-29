<%@ page contentType="text/html;charset=UTF-8" import="beans.Utilisateur, beans.Indicateurs, util.Securite" %>
<% Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Accueil</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <h1>Bienvenue <%= Securite.echapper(u.getPrenom())%> <%= Securite.echapper(u.getNom())%></h1>
                    <p class="sous-titre">Connecté en tant que <span class="statut role"><%= u.getRole()%></span></p>
                </div>
            </div>
            <%
                Indicateurs ind = (Indicateurs) request.getAttribute("indicateurs");
                if (ind != null) {
            %>
            <h3>Indicateurs</h3>
            <dl class="releve">
                <div><dt>Commandes (hors annulées)</dt><dd><%= ind.getNbCommandes()%></dd></div>
                <div><dt>Commandes à livrer</dt><dd><%= ind.getNbCommandesALivrer()%></dd></div>
                <div><dt>Montant des ventes (factures TTC, hors annulées)</dt><dd><%= ind.getVentesTtc().toPlainString()%></dd></div>
                <div><dt>Factures non réglées</dt><dd><%= ind.getNbFacturesImpayees()%></dd></div>
                <div><dt>Reste à encaisser</dt><dd><%= ind.getResteAPayer().toPlainString()%></dd></div>
                <div><dt>Règlements enregistrés</dt><dd><%= ind.getNbReglements()%> <small>(<%= ind.getTotalReglements().toPlainString()%>)</small></dd></div>
            </dl>
            <% } %>
            <h3>Accès rapide</h3>
            <ul class="modules">
                <% if (u.aAcces("COMMERCIAL")) { %>
                <li><a href="clients"><strong>Clients</strong><span>Fiches, recherche et historique</span></a></li>
                    <% }%>
                    <% if (u.aAcces("COMMERCIAL", "MAGASINIER")) { %>
                <li><a href="produits"><strong>Produits</strong><span>Catalogue, prix et stock</span></a></li>
                    <% }%>
                    <% if ("ADMIN".equals(u.getRole())) { %>
                <li><a href="utilisateurs"><strong>Utilisateurs</strong><span>Comptes et rôles</span></a></li>
                    <% }%>
                    <% if (u.aAcces("COMMERCIAL", "MAGASINIER")) { %>
                <li><a href="commandes"><strong>Commandes</strong><span>Brouillons, validation et suivi</span></a></li>
                    <% }%>
                    <% if (u.aAcces("COMMERCIAL", "MAGASINIER", "COMPTABLE")) { %>
                <li><a href="bons"><strong>Bons de livraison</strong><span>Livraisons et sorties de stock</span></a></li>
                    <% }%>
                    <% if (u.aAcces("COMMERCIAL", "COMPTABLE")) { %>
                <li><a href="factures"><strong>Factures</strong><span>Facturation des livraisons</span></a></li>
                    <% }%>
                    <% if (u.aAcces("COMMERCIAL", "COMPTABLE")) { %>
                <li><a href="reglements"><strong>Règlements</strong><span>Paiements reçus</span></a></li>
                    <% }%>
            </ul>
        </main>
    </body>
</html>
