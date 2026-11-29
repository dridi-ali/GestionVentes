<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.Client, util.Securite" %>
<jsp:useBean id="commande" class="beans.Commande" scope="request" />
<%
    boolean nouveau = commande.getIdCommande() == 0;
    List<Client> clients = (List<Client>) request.getAttribute("clients");
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Commande</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="commandes">Commandes</a>
                    <h1><%= nouveau ? "Nouvelle commande" : "Modifier l'en-tête de la commande"%></h1>
                </div>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <div class="panneau">
                <form method="POST" action="commandes" class="formulaire">
                    <input type="hidden" name="action" value="enregistrer">
                    <input type="hidden" name="idCommande" value="<%= nouveau ? "" : String.valueOf(commande.getIdCommande())%>">

                    <label class="champ"><span>Client</span>
                        <select name="idClient" required>
                            <option value="">-- choisir --</option>
                            <% for (Client c : clients) {%>
                            <option value="<%= c.getIdClient()%>" <%= c.getIdClient() == commande.getIdClient() ? "selected" : ""%>>
                                <%= Securite.echapper(c.getRaisonSociale())%></option>
                                <% }%>
                        </select></label>

                    <label class="champ"><span>Date</span>
                        <input type="date" name="dateCommande" required value="<%= commande.getDateCommande()%>"></label>

                    <div class="boutons">
                        <input type="submit" value="<%= nouveau ? "Créer et ajouter des lignes" : "Enregistrer"%>">
                        <a class="btn secondaire" href="commandes">Retour</a>
                    </div>
                </form>
            </div>
        </main>
    </body>
</html>
