<%@ page contentType="text/html;charset=UTF-8" import="util.Securite" %>
<jsp:useBean id="produit" class="beans.Produit" scope="request" />
<%
    boolean nouveau = produit.getIdProduit() == 0;
    boolean avecErreur = request.getAttribute("erreur") != null;
%>
<html>
    <head>
        <title>Produit</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2><%= nouveau ? "Nouveau produit" : "Modifier le produit"%></h2>

        <% if (avecErreur) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <form method="POST" action="produits">
            <input type="hidden" name="idProduit"
                   value="<%= nouveau ? "" : String.valueOf(produit.getIdProduit())%>">

            Référence :
            <input type="text" name="reference" required maxlength="30"
                   value="<%= Securite.echapper(produit.getReference())%>"><br>

            Désignation :
            <input type="text" name="designation" required maxlength="100"
                   value="<%= Securite.echapper(produit.getDesignation())%>"><br>

            Prix unitaire HT :
            <input type="number" name="prixHt" required min="0" step="0.001"
                   value="<%= (nouveau && !avecErreur) ? "" : produit.getPrixHt().toPlainString()%>"><br>

            Taux de TVA (%) :
            <input type="number" name="tauxTva" required min="0" max="100" step="0.01"
                   value="<%= produit.getTauxTva().toPlainString()%>"><br>

            Quantité en stock :
            <input type="number" name="quantiteStock" required min="0" step="1"
                   value="<%= (nouveau && !avecErreur) ? "" : String.valueOf(produit.getQuantiteStock())%>"><br>

            Actif :
            <input type="checkbox" name="actif" <%= produit.isActif() ? "checked" : ""%>><br>

            <input type="submit" value="Enregistrer">
        </form>

        <a href="produits">Retour</a>
    </body>
</html>