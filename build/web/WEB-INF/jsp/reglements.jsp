<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, java.math.BigDecimal, beans.Reglement, util.Securite" %>
<%
    List<Reglement> reglements = (List<Reglement>) request.getAttribute("reglements");
    BigDecimal total = BigDecimal.ZERO;
    for (Reglement r : reglements)
        total = total.add(r.getMontant());
%>
<html>
    <head>
        <title>Règlements</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Règlements</h2>
        <a href="accueil">Accueil</a> | <a href="factures">Factures</a>
        <p>Pour enregistrer un règlement, ouvrez la facture concernée.</p>

        <table>
            <tr><th>Date</th><th>Facture</th><th>Client</th><th>Mode</th><th>Référence</th><th>Montant</th></tr>
                    <% for (Reglement r : reglements) {%>
            <tr>
                <td><%= r.getDateReglement()%></td>
                <td><a href="factures?action=detail&id=<%= r.getIdFacture()%>"><%= Securite.echapper(r.getNumeroFacture())%></a></td>
                <td><%= Securite.echapper(r.getNomClient())%></td>
                <td><%= Securite.echapper(r.getModeLibelle())%></td>
                <td><%= Securite.echapper(r.getReference())%></td>
                <td><%= r.getMontant().toPlainString()%></td>
            </tr>
            <% }%>
        </table>
        <p><b>Total des règlements :</b> <%= total.toPlainString()%></p>
    </body>
</html>