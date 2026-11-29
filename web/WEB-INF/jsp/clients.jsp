<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.Client, util.Securite" %>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Clients</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <h1>Clients</h1>
                <div class="actions"><a class="btn" href="clients?action=nouveau">+ Nouveau client</a></div>
            </div>
            <form method="GET" action="clients" class="filtres">
                <label class="champ large"><span>Recherche</span>
                    <input type="text" name="q" placeholder="Raison sociale..."
                           value="<%= Securite.echapper(request.getParameter("q"))%>"></label>
                <div class="boutons"><input type="submit" value="Rechercher"></div>
            </form>
            <div class="tableau">
                <table>
                    <tr><th>Raison sociale</th><th>Téléphone</th><th>Email</th><th>Actions</th></tr>
                            <%
                                List<Client> clients = (List<Client>) request.getAttribute("clients");
                                for (Client c : clients) {
                            %>
                    <tr>
                        <td class="fort"><%= Securite.echapper(c.getRaisonSociale())%></td>
                        <td><%= Securite.echapper(c.getTelephone())%></td>
                        <td><%= Securite.echapper(c.getEmail())%></td>
                        <td>
                            <div class="actions-ligne">
                                <a href="clients?action=modifier&id=<%= c.getIdClient()%>">Modifier</a>
                                <a href="clients?action=historique&id=<%= c.getIdClient()%>">Historique</a>
                                <form method="POST" action="clients"
                                      onsubmit="return confirm('Désactiver ce client ?');">
                                    <input type="hidden" name="action" value="desactiver">
                                    <input type="hidden" name="id" value="<%= c.getIdClient()%>">
                                    <input type="submit" value="Désactiver" class="lien-bouton danger">
                                </form>
                            </div>
                        </td>
                    </tr>
                    <% }%>
                    <% if (clients.isEmpty()) { %>
                    <tr><td colspan="4" class="vide">Aucun client trouvé.</td></tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
