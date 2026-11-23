<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.Utilisateur, util.Securite" %>
<% Utilisateur moi = (Utilisateur) session.getAttribute("utilisateur"); %>
<html>
    <head>
        <title>Utilisateurs</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Utilisateurs</h2>
        <a href="accueil">Accueil</a> |
        <a href="utilisateurs?action=nouveau">+ Nouveau compte</a>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% } %>

        <table>
            <tr><th>Nom</th><th>Prénom</th><th>Email</th><th>Rôle</th><th>Statut</th><th>Actions</th></tr>
                    <%
                        List<Utilisateur> comptes = (List<Utilisateur>) request.getAttribute("comptes");
                        for (Utilisateur c : comptes) {
                    %>
            <tr>
                <td><%= Securite.echapper(c.getNom())%></td>
                <td><%= Securite.echapper(c.getPrenom())%></td>
                <td><%= Securite.echapper(c.getEmail())%></td>
                <td><%= Securite.echapper(c.getRole())%></td>
                <td><%= c.isActif() ? "Actif" : "<span style='color:red'>Inactif</span>"%></td>
                <td>
                    <a href="utilisateurs?action=modifier&id=<%= c.getIdUtilisateur()%>">Modifier</a>
                    <% if (!c.isActif()) {%>
                    <form method="POST" action="utilisateurs" style="display:inline">
                        <input type="hidden" name="action" value="activer">
                        <input type="hidden" name="id" value="<%= c.getIdUtilisateur()%>">
                        <input type="submit" value="Activer" class="lien-bouton">
                    </form>
                    <% } else if (c.getIdUtilisateur() != moi.getIdUtilisateur()) {%>
                    <form method="POST" action="utilisateurs" style="display:inline"
                          onsubmit="return confirm('Désactiver ce compte ?');">
                        <input type="hidden" name="action" value="desactiver">
                        <input type="hidden" name="id" value="<%= c.getIdUtilisateur()%>">
                        <input type="submit" value="Désactiver" class="lien-bouton">
                    </form>
                    <% } %>
                </td>
            </tr>
            <% }%>
        </table>
    </body>
</html>