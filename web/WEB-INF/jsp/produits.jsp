<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, beans.Produit, beans.Utilisateur, util.Securite" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean peutModifier = u.aAcces("MAGASINIER");
    String q = request.getParameter("q");
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Produits</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <h1>Produits</h1>
                <% if (peutModifier) { %>
                <div class="actions"><a class="btn" href="produits?action=nouveau">+ Nouveau produit</a></div>
                <% } %>
            </div>
            <form method="GET" action="produits" class="filtres">
                <label class="champ large"><span>Recherche</span>
                    <input type="text" name="q" placeholder="Référence ou désignation..."
                           value="<%= Securite.echapper(q)%>"></label>
                <div class="boutons"><input type="submit" value="Rechercher"></div>
            </form>
            <div class="tableau">
                <table>
                    <tr>
                        <th>Référence</th><th>Désignation</th><th class="num">Prix HT</th><th class="num">TVA %</th>
                        <th class="num">Prix TTC</th><th class="num">Stock</th><th>Disponibilité</th><th>Statut</th>
                                <% if (peutModifier) { %><th>Actions</th><% } %>
                    </tr>
                    <%
                        List<Produit> produits = (List<Produit>) request.getAttribute("produits");
                        for (Produit p : produits) {
                    %>
                    <tr>
                        <td><span class="code"><%= Securite.echapper(p.getReference())%></span></td>
                        <td class="fort"><%= Securite.echapper(p.getDesignation())%></td>
                        <td class="num"><%= p.getPrixHt().toPlainString()%></td>
                        <td class="num"><%= p.getTauxTva().toPlainString()%></td>
                        <td class="num"><%= p.getPrixTtc().toPlainString()%></td>
                        <td class="num"><%= p.getQuantiteStock()%></td>
                        <td><%= p.getQuantiteStock() > 0 ? "En stock" : "<span class='statut rupture'>Rupture</span>"%></td>
                        <td><span class="statut <%= p.isActif() ? "actif" : "inactif"%>"><%= p.isActif() ? "Actif" : "Inactif"%></span></td>
                        <% if (peutModifier) {%>
                        <td><a href="produits?action=modifier&id=<%= p.getIdProduit()%>">Modifier</a></td>
                        <% } %>
                    </tr>
                    <% }%>
                    <% if (produits.isEmpty()) { %>
                    <tr><td colspan="9" class="vide">Aucun produit trouvé.</td></tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
