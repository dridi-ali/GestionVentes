<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.*, util.Securite" %>
<jsp:useBean id="commande" class="beans.Commande" scope="request" />
<%
    Map<String, String> saisies = (Map<String, String>) request.getAttribute("saisies");
    String dateVal = (saisies != null && saisies.get("date") != null)
            ? saisies.get("date") : java.time.LocalDate.now().toString();
%>
<html>
    <head>
        <title>Nouveau bon de livraison</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Nouveau bon de livraison</h2>
        <p>
            <b>Commande :</b> <%= Securite.echapper(commande.getNumero())%> (<%= commande.getStatutLibelle()%>)<br>
            <b>Client :</b> <%= Securite.echapper(commande.getNomClient())%>
        </p>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <form method="POST" action="bons">
            <input type="hidden" name="idCommande" value="<%= commande.getIdCommande()%>">
            Date du BL :
            <input type="date" name="dateBl" required
                   min="<%= commande.getDateCommande()%>" max="<%= java.time.LocalDate.now()%>"
                   value="<%= Securite.echapper(dateVal)%>">

            <table>
                <tr><th>Référence</th><th>Désignation</th><th>Commandé</th><th>Déjà livré</th>
                    <th>Reste à livrer</th><th>Stock</th><th>Quantité à livrer</th></tr>
                        <% for (LigneCommande l : commande.getLignes()) {
                                int reste = l.getResteALivrer();
                                int max = Math.min(reste, l.getQuantiteStock());
                                String saisie = (saisies != null && saisies.get("qte_" + l.getIdLigne()) != null)
                                        ? saisies.get("qte_" + l.getIdLigne()) : "";
                        %>
                <tr>
                    <td><%= Securite.echapper(l.getReference())%></td>
                    <td><%= Securite.echapper(l.getDesignation())%></td>
                    <td><%= l.getQuantite()%></td>
                    <td><%= l.getQuantiteLivree()%></td>
                    <td><%= reste%></td>
                    <td><%= l.getQuantiteStock()%></td>
                    <td>
                        <input type="number" name="qte_<%= l.getIdLigne()%>" min="0" max="<%= max%>" step="1"
                               value="<%= Securite.echapper(saisie)%>" <%= reste == 0 ? "disabled" : ""%>>
                    </td>
                </tr>
                <% }%>
            </table>
            <br>
            <input type="submit" value="Créer le bon de livraison">
        </form>

        <a href="commandes?action=detail&id=<%= commande.getIdCommande()%>">Retour à la commande</a>
    </body>
</html>
