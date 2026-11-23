<%@ page contentType="text/html;charset=UTF-8" %>
<%
    // the real cause goes to the server log, not to the user
    Throwable t = (Throwable) request.getAttribute("javax.servlet.error.exception");
    if (t != null)
        t.printStackTrace();
%>
<html>
    <head>
        <title>Erreur</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Une erreur est survenue</h2>
        <p>La page demandée est introuvable ou l'opération a échoué. Veuillez réessayer.</p>
        <a href="${pageContext.request.contextPath}/accueil">Retour à l'accueil</a>
    </body>
</html>