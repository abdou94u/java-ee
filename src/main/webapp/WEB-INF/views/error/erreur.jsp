<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Erreur"/>
<c:set var="pageSubtitle" value="L'opération n'a pas pu être réalisée"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Opération impossible</h2>
            <p>Le message ci-dessous explique la cause probable.</p>
        </div>
    </div>

    <div class="alert alert-erreur">
        <span>&#9888;</span>
        <div><c:out value="${empty messageErreur ? 'Une erreur inattendue est survenue.' : messageErreur}"/></div>
    </div>

    <div class="barre-actions">
        <a class="btn btn-primaire" href="${ctx}/app/dashboard">Tableau de bord</a>
        <a class="btn btn-secondaire" href="javascript:history.back()">Retour</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
