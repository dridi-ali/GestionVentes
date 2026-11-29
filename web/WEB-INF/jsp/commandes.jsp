<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, beans.Commande, beans.Client, beans.Utilisateur, util.Securite" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean peutModifier = u.aAcces("COMMERCIAL");
    String fClient = request.getParameter("client") == null ? "" : request.getParameter("client");
    String fDu = request.getParameter("du") == null ? "" : request.getParameter("du");
    String fAu = request.getParameter("au") == null ? "" : request.getParameter("au");
    String fStatut = request.getParameter("statut") == null ? "" : request.getParameter("statut");
    String[] statuts = {"BROUILLON", "VALIDEE", "PARTIELLEMENT_LIVREE", "LIVREE", "ANNULEE"};
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Commandes</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <h1>Commandes</h1>
                <% if (peutModifier) { %>
                <div class="actions"><a class="btn" href="commandes?action=nouveau">+ Nouvelle commande</a></div>
                <% } %>
            </div>

            <form method="GET" action="commandes" class="filtres">
                <label class="champ"><span>Client</span>
                    <select name="client">
                        <option value="">Tous</option>
                        <% for (Client c : clients) {%>
                        <option value="<%= c.getIdClient()%>" <%= String.valueOf(c.getIdClient()).equals(fClient) ? "selected" : ""%>>
                            <%= Securite.echapper(c.getRaisonSociale())%></option>
                            <% }%>
                    </select></label>
                <label class="champ etroit"><span>Du</span> <input type="date" name="du" value="<%= Securite.echapper(fDu)%>"></label>
                <label class="champ etroit"><span>Au</span> <input type="date" name="au" value="<%= Securite.echapper(fAu)%>"></label>
                <label class="champ"><span>Statut</span>
                    <select name="statut">
                        <option value="">Tous</option>
                        <% for (String s : statuts) {%>
                        <option value="<%= s%>" <%= s.equals(fStatut) ? "selected" : ""%>><%= s.replace('_', ' ')%></option>
                        <% } %>
                    </select></label>
                <div class="boutons">
                    <input type="submit" value="Filtrer">
                    <a href="commandes">Réinitialiser</a>
                </div>
            </form>

            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th>
                        <th class="num">Total HT</th><th class="num">TVA</th><th class="num">Total TTC</th></tr>
                            <% for (Commande c : commandes) {%>
                    <tr>
                        <td><a class="code" href="commandes?action=detail&id=<%= c.getIdCommande()%>"><%= Securite.echapper(c.getNumero())%></a></td>
                        <td><%= c.getDateCommande()%></td>
                        <td class="fort"><%= Securite.echapper(c.getNomClient())%></td>
                        <td><span class="statut <%= c.getStatut().toLowerCase()%>"><%= c.getStatutLibelle()%></span></td>
                        <td class="num"><%= c.getTotalHt().toPlainString()%></td>
                        <td class="num"><%= c.getTotalTva().toPlainString()%></td>
                        <td class="num fort"><%= c.getTotalTtc().toPlainString()%></td>
                    </tr>
                    <% }%>
                    <% if (commandes.isEmpty()) { %>
                    <tr><td colspan="7" class="vide">Aucune commande ne correspond à ces filtres.</td></tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
