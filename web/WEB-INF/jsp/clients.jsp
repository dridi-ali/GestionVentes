<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.Client, util.Securite" %>
<html>
    <head>
        <title>Clients</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Clients</h2>
        <a href="accueil">Accueil</a>
        <form method="GET" action="clients">
            <input type="text" name="q" placeholder="Rechercher..."
                   value="<%= Securite.echapper(request.getParameter("q"))%>">
            <input type="submit" value="OK">
            <a href="clients?action=nouveau">+ Nouveau client</a>
        </form>
        <table>
            <tr><th>Raison sociale</th><th>Téléphone</th><th>Email</th><th>Actions</th></tr>
                    <%
                        List<Client> clients = (List<Client>) request.getAttribute("clients");
                        for (Client c : clients) {
                    %>
            <tr>
                <td><%= Securite.echapper(c.getRaisonSociale())%></td>
                <td><%= Securite.echapper(c.getTelephone())%></td>
                <td><%= Securite.echapper(c.getEmail())%></td>
                <td>
                    <a href="clients?action=modifier&id=<%= c.getIdClient()%>">Modifier</a>
                    <a href="clients?action=historique&id=<%= c.getIdClient()%>">Historique</a>
                    <form method="POST" action="clients" style="display:inline"
                          onsubmit="return confirm('Désactiver ce client ?');">
                        <input type="hidden" name="action" value="desactiver">
                        <input type="hidden" name="id" value="<%= c.getIdClient()%>">
                        <input type="submit" value="Désactiver" class="lien-bouton">
                    </form>
                </td>
            </tr>
            <% }%>
        </table>
    </body>
</html>