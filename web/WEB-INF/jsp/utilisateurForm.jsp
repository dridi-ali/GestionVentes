<%@ page contentType="text/html;charset=UTF-8" import="beans.Utilisateur, util.Securite" %>
<jsp:useBean id="compte" class="beans.Utilisateur" scope="request" />
<%
    Utilisateur moi = (Utilisateur) session.getAttribute("utilisateur");
    boolean nouveau = compte.getIdUtilisateur() == 0;
    boolean soiMeme = !nouveau && compte.getIdUtilisateur() == moi.getIdUtilisateur();
    String[] roles = {"ADMIN", "COMMERCIAL", "MAGASINIER", "COMPTABLE"};
%>
<html>
    <head>
        <title>Compte utilisateur</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2><%= nouveau ? "Nouveau compte" : "Modifier le compte"%></h2>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <form method="POST" action="utilisateurs">
            <input type="hidden" name="idUtilisateur"
                   value="<%= nouveau ? "" : String.valueOf(compte.getIdUtilisateur())%>">

            Nom :
            <input type="text" name="nom" required maxlength="50"
                   value="<%= Securite.echapper(compte.getNom())%>"><br>

            Prénom :
            <input type="text" name="prenom" maxlength="50"
                   value="<%= Securite.echapper(compte.getPrenom())%>"><br>

            Email :
            <input type="email" name="email" required maxlength="100"
                   value="<%= Securite.echapper(compte.getEmail())%>"><br>

            Rôle :
            <% if (soiMeme) {%>
            <input type="hidden" name="role" value="<%= Securite.echapper(compte.getRole())%>">
            <b><%= Securite.echapper(compte.getRole())%></b> (vous ne pouvez pas modifier votre propre rôle)<br>
            <% } else { %>
            <select name="role">
                <% for (String r : roles) {%>
                <option value="<%= r%>" <%= r.equals(compte.getRole()) ? "selected" : ""%>><%= r%></option>
                <% } %>
            </select><br>
            <% }%>

            Mot de passe :
            <input type="password" name="motDePasse" maxlength="72" autocomplete="new-password"
                   <%= nouveau ? "required" : ""%>>
            <%= nouveau ? "" : "(laisser vide pour ne pas le changer)"%><br>

            <input type="submit" value="Enregistrer">
        </form>

        <a href="utilisateurs">Retour</a>
    </body>
</html>