<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, beans.Produit, beans.Utilisateur, util.Securite" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean peutModifier = u.aAcces("MAGASINIER");
    String q = request.getParameter("q");
%>
<html>
    <head>
        <title>Produits</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Produits</h2>
        <a href="accueil">Accueil</a>
        <form method="GET" action="produits">
            <input type="text" name="q" placeholder="Référence ou désignation..."
                   value="<%= Securite.echapper(q)%>">
            <input type="submit" value="OK">
            <% if (peutModifier) { %>
            <a href="produits?action=nouveau">+ Nouveau produit</a>
            <% } %>
        </form>
        <table border="1">
            <tr>
                <th>Référence</th><th>Désignation</th><th>Prix HT</th><th>TVA %</th>
                <th>Prix TTC</th><th>Stock</th><th>Disponibilité</th><th>Statut</th>
                <% if (peutModifier) { %><th>Actions</th><% } %>
            </tr>
            <%
                List<Produit> produits = (List<Produit>) request.getAttribute("produits");
                for (Produit p : produits) {
            %>
            <tr>
                <td><%= Securite.echapper(p.getReference())%></td>
                <td><%= Securite.echapper(p.getDesignation())%></td>
                <td><%= p.getPrixHt().toPlainString()%></td>
                <td><%= p.getTauxTva().toPlainString()%></td>
                <td><%= p.getPrixTtc().toPlainString()%></td>
                <td><%= p.getQuantiteStock()%></td>
                <td><%= p.getQuantiteStock() > 0 ? "En stock" : "<span style='color:red'>Rupture</span>"%></td>
                <td><%= p.isActif() ? "Actif" : "Inactif"%></td>
                <% if (peutModifier) {%>
                <td><a href="produits?action=modifier&id=<%= p.getIdProduit()%>">Modifier</a></td>
                <% } %>
            </tr>
            <% }%>
        </table>
    </body>
</html>