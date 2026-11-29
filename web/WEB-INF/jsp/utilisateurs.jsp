<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.Utilisateur, util.Securite" %>
<% Utilisateur moi = (Utilisateur) session.getAttribute("utilisateur"); %>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Utilisateurs</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <h1>Utilisateurs</h1>
                <div class="actions"><a class="btn" href="utilisateurs?action=nouveau">+ Nouveau compte</a></div>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% } %>

            <div class="tableau">
                <table>
                    <tr><th>Nom</th><th>Prénom</th><th>Email</th><th>Rôle</th><th>Statut</th><th>Actions</th></tr>
                            <%
                                List<Utilisateur> comptes = (List<Utilisateur>) request.getAttribute("comptes");
                                for (Utilisateur c : comptes) {
                            %>
                    <tr>
                        <td class="fort"><%= Securite.echapper(c.getNom())%></td>
                        <td><%= Securite.echapper(c.getPrenom())%></td>
                        <td><%= Securite.echapper(c.getEmail())%></td>
                        <td><span class="statut role"><%= Securite.echapper(c.getRole())%></span></td>
                        <td><span class="statut <%= c.isActif() ? "actif" : "inactif"%>"><%= c.isActif() ? "Actif" : "Inactif"%></span></td>
                        <td>
                            <div class="actions-ligne">
                                <a href="utilisateurs?action=modifier&id=<%= c.getIdUtilisateur()%>">Modifier</a>
                                <% if (!c.isActif()) {%>
                                <form method="POST" action="utilisateurs">
                                    <input type="hidden" name="action" value="activer">
                                    <input type="hidden" name="id" value="<%= c.getIdUtilisateur()%>">
                                    <input type="submit" value="Activer" class="lien-bouton">
                                </form>
                                <% } else if (c.getIdUtilisateur() != moi.getIdUtilisateur()) {%>
                                <form method="POST" action="utilisateurs"
                                      onsubmit="return confirm('Désactiver ce compte ?');">
                                    <input type="hidden" name="action" value="desactiver">
                                    <input type="hidden" name="id" value="<%= c.getIdUtilisateur()%>">
                                    <input type="submit" value="Désactiver" class="lien-bouton danger">
                                </form>
                                <% } %>
                            </div>
                        </td>
                    </tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
