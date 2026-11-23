<%@ page contentType="text/html;charset=UTF-8" import="util.Securite" %>
<jsp:useBean id="client" class="beans.Client" scope="request" />
<html>
    <head>
        <title>Client</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2><%= client.getIdClient() == 0 ? "Nouveau client" : "Modifier le client"%></h2>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <form method="POST" action="clients">
            <input type="hidden" name="idClient"
                   value="<%= client.getIdClient() == 0 ? "" : String.valueOf(client.getIdClient())%>">

            Raison sociale :
            <input type="text" name="raisonSociale" required maxlength="100"
                   value="<%= Securite.echapper(client.getRaisonSociale())%>"><br>

            Adresse :
            <input type="text" name="adresse" maxlength="200"
                   value="<%= Securite.echapper(client.getAdresse())%>"><br>

            Téléphone :
            <input type="tel" name="telephone" maxlength="20" pattern="[0-9+ ]{8,15}"
                   title="8 à 15 chiffres (le + et les espaces sont acceptés)"
                   value="<%= Securite.echapper(client.getTelephone())%>"><br>

            Email :
            <input type="email" name="email" maxlength="100"
                   value="<%= Securite.echapper(client.getEmail())%>"><br>

            Identifiant fiscal :
            <input type="text" name="identifiantFiscal" maxlength="30"
                   value="<%= Securite.echapper(client.getIdentifiantFiscal())%>"><br>

            <input type="submit" value="Enregistrer">
        </form>

        <a href="clients">Retour</a>
    </body>
</html>