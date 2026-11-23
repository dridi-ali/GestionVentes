<%@ page contentType="text/html;charset=UTF-8" %>
<html>
    <head>
        <title>Connexion</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Connexion</h2>
        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= request.getAttribute("erreur")%></p>
        <% }%>
        <form method="POST" action="login">
            Email : <input type="email" name="email" required><br>
            Mot de passe : <input type="password" name="motDePasse" required><br>
            <input type="submit" value="Se connecter">
        </form>
    </body>
</html>