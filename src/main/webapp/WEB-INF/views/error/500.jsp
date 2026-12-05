<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Erreur serveur - VentePro</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="login-page">
    <div class="login-card" style="text-align:center;">
        <div style="font-size:42px;line-height:1;margin-bottom:14px;">&#9888;</div>
        <h2>Erreur serveur</h2>
        <p class="sous-titre">
            Une erreur inattendue s'est produite. Vérifiez la connexion à la base de données
            puis réessayez.
        </p>
        <c:if test="${not empty requestScope['jakarta.servlet.error.message']}">
            <p class="muted petit" style="word-break:break-word;">
                <c:out value="${requestScope['jakarta.servlet.error.message']}"/>
            </p>
        </c:if>
        <c:choose>
            <c:when test="${not empty sessionScope.utilisateur}">
                <a class="btn btn-primaire" href="${ctx}/app/dashboard">Retour au tableau de bord</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-primaire" href="${ctx}/login">Se connecter</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>
</body>
</html>
