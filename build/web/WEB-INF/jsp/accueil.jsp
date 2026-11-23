<%@ page contentType="text/html;charset=UTF-8" import="beans.Utilisateur, beans.Indicateurs, util.Securite" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
<% Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");%>
<html>
    <head>
        <title>Accueil</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Bienvenue <%= Securite.echapper(u.getPrenom())%> <%= Securite.echapper(u.getNom())%>
            (<%= u.getRole()%>)</h2>
            <%
                Indicateurs ind = (Indicateurs) request.getAttribute("indicateurs");
                if (ind != null) {
            %>
        <h3>Indicateurs</h3>
        <table>
            <tr><th>Commandes (hors annulées)</th><td><%= ind.getNbCommandes()%></td></tr>
            <tr><th>Commandes à livrer</th><td><%= ind.getNbCommandesALivrer()%></td></tr>
            <tr><th>Montant des ventes (factures TTC, hors annulées)</th><td><%= ind.getVentesTtc().toPlainString()%></td></tr>
            <tr><th>Factures non réglées</th><td><%= ind.getNbFacturesImpayees()%></td></tr>
            <tr><th>Reste à encaisser</th><td><%= ind.getResteAPayer().toPlainString()%></td></tr>
            <tr><th>Règlements enregistrés</th><td><%= ind.getNbReglements()%> (<%= ind.getTotalReglements().toPlainString()%>)</td></tr>
        </table>
        <% } %>
        <ul>
            <% if (u.aAcces("COMMERCIAL")) { %>
            <li><a href="clients">Clients</a></li>
                <% }%>
                <% if (u.aAcces("COMMERCIAL", "MAGASINIER")) { %>
            <li><a href="produits">Produits</a></li>
                <% }%>
                <% if ("ADMIN".equals(u.getRole())) { %>
            <li><a href="utilisateurs">Utilisateurs</a></li>
                <% }%>
                <% if (u.aAcces("COMMERCIAL", "MAGASINIER")) { %>
            <li><a href="commandes">Commandes</a></li>
                <% }%>
                <% if (u.aAcces("COMMERCIAL", "MAGASINIER", "COMPTABLE")) { %>
            <li><a href="bons">Bons de livraison</a></li>
                <% }%>
                <% if (u.aAcces("COMMERCIAL", "COMPTABLE")) { %>
            <li><a href="factures">Factures</a></li>
                <% }%>
                <% if (u.aAcces("COMMERCIAL", "COMPTABLE")) { %>
            <li><a href="reglements">Règlements</a></li>
                <% }%>
        </ul>
        <a href="logout">Se déconnecter</a>
    </body>
</html>