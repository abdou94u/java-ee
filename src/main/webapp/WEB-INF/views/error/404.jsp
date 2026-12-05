<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Page introuvable - VentePro</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="login-page">
    <div class="login-card" style="text-align:center;">
        <div style="font-size:42px;line-height:1;margin-bottom:14px;">&#128269;</div>
        <h2>Page introuvable</h2>
        <p class="sous-titre">L'adresse demandée n'existe pas ou le document a été déplacé.</p>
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
