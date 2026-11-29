<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, java.math.BigDecimal, beans.Client, beans.LigneFacture, util.Securite" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    Client client = (Client) request.getAttribute("client");
    Map<Integer, List<LigneFacture>> groupes = (Map<Integer, List<LigneFacture>>) request.getAttribute("groupes");
    Set<Integer> selection = (Set<Integer>) request.getAttribute("selection");
    String dateVal = request.getAttribute("dateSaisie") != null
            ? (String) request.getAttribute("dateSaisie") : java.time.LocalDate.now().toString();
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Nouvelle facture</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="factures">Liste des factures</a>
                    <h1>Nouvelle facture</h1>
                </div>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% } %>

            <h3>1. Client</h3>
            <% if (clients.isEmpty()) { %>
            <p class="note">Aucun client n'a de livraison à facturer.</p>
            <% } else { %>
            <form method="GET" action="factures" class="filtres">
                <input type="hidden" name="action" value="nouveau">
                <label class="champ large"><span>Client</span>
                    <select name="client" required>
                        <option value="">-- choisir --</option>
                        <% for (Client c : clients) {%>
                        <option value="<%= c.getIdClient()%>"
                                <%= (client != null && client.getIdClient() == c.getIdClient()) ? "selected" : ""%>>
                            <%= Securite.echapper(c.getRaisonSociale())%></option>
                            <% } %>
                    </select></label>
                <div class="boutons"><input type="submit" value="Afficher les livraisons à facturer" class="secondaire"></div>
            </form>
            <% } %>

            <% if (client != null) {%>
            <h3>2. Bons de livraison de <%= Securite.echapper(client.getRaisonSociale())%></h3>
            <% if (groupes == null || groupes.isEmpty()) { %>
            <p class="note">Rien à facturer pour ce client.</p>
            <% } else {%>
            <form method="POST" action="factures">
                <input type="hidden" name="action" value="creer">
                <input type="hidden" name="idClient" value="<%= client.getIdClient()%>">

                <% for (Map.Entry<Integer, List<LigneFacture>> e : groupes.entrySet()) {
                        List<LigneFacture> ls = e.getValue();
                        BigDecimal totalTtc = BigDecimal.ZERO;
                        for (LigneFacture l : ls) {
                            totalTtc = totalTtc.add(l.getMontantTtc());
                        }
                        boolean coche = selection != null && selection.contains(e.getKey());
                %>
                <p>
                    <label class="champ case">
                        <input type="checkbox" name="bl" value="<%= e.getKey()%>" <%= coche ? "checked" : ""%>>
                        <span><span class="code">BL <%= Securite.echapper(ls.get(0).getNumeroBl())%></span> du <%= ls.get(0).getDateBl()%>
                            : total TTC à facturer <b><%= totalTtc.toPlainString()%></b></span>
                    </label>
                </p>
                <div class="tableau">
                    <table>
                        <tr><th>Référence</th><th>Désignation</th><th class="num">Quantité à facturer</th><th class="num">Prix unitaire HT</th>
                            <th class="num">TVA %</th><th class="num">Montant HT</th><th class="num">Montant TTC</th></tr>
                                <% for (LigneFacture l : ls) {%>
                        <tr>
                            <td><span class="code"><%= Securite.echapper(l.getReference())%></span></td>
                            <td class="fort"><%= Securite.echapper(l.getDesignation())%></td>
                            <td class="num"><%= l.getQuantiteFacturee()%></td>
                            <td class="num"><%= l.getPrixUnitaireHt().toPlainString()%></td>
                            <td class="num"><%= l.getTauxTva().toPlainString()%></td>
                            <td class="num"><%= l.getMontantHt().toPlainString()%></td>
                            <td class="num"><%= l.getMontantTtc().toPlainString()%></td>
                        </tr>
                        <% } %>
                    </table>
                </div>
                <% }%>

                <div class="filtres">
                    <label class="champ etroit"><span>Date de la facture</span>
                        <input type="date" name="dateFacture" required max="<%= java.time.LocalDate.now()%>"
                               value="<%= Securite.echapper(dateVal)%>"></label>
                    <div class="boutons"><input type="submit" value="Créer la facture"></div>
                </div>
            </form>
            <% } %>
            <% }%>
        </main>
    </body>
</html>
