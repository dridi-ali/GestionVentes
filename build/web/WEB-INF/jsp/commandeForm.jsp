<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.Client, util.Securite" %>
<jsp:useBean id="commande" class="beans.Commande" scope="request" />
<%
    boolean nouveau = commande.getIdCommande() == 0;
    List<Client> clients = (List<Client>) request.getAttribute("clients");
%>
<html>
    <head>
        <title>Commande</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2><%= nouveau ? "Nouvelle commande" : "Modifier l'en-tête de la commande"%></h2>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <form method="POST" action="commandes">
            <input type="hidden" name="action" value="enregistrer">
            <input type="hidden" name="idCommande" value="<%= nouveau ? "" : String.valueOf(commande.getIdCommande())%>">

            Client :
            <select name="idClient" required>
                <option value="">-- choisir --</option>
                <% for (Client c : clients) {%>
                <option value="<%= c.getIdClient()%>" <%= c.getIdClient() == commande.getIdClient() ? "selected" : ""%>>
                    <%= Securite.echapper(c.getRaisonSociale())%></option>
                    <% }%>
            </select><br>

            Date :
            <input type="date" name="dateCommande" required value="<%= commande.getDateCommande()%>"><br>

            <input type="submit" value="<%= nouveau ? "Créer et ajouter des lignes" : "Enregistrer"%>">
        </form>

        <a href="commandes">Retour</a>
    </body>
</html>