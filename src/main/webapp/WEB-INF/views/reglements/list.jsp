<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Règlements"/>
<c:set var="pageSubtitle" value="Encaissements et suivi du reste à payer"/>
<c:set var="activeMenu" value="reglements"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Journal des règlements</h2>
            <p>Chaque règlement est rattaché à une facture.</p>
        </div>
        <a class="btn btn-primaire" href="${ctx}/app/reglements?action=form">+ Enregistrer un règlement</a>
    </div>

    <c:choose>
        <c:when test="${empty reglements}">
            <div class="empty">Aucun règlement enregistré.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Date</th>
                        <th>Facture</th>
                        <th>Client</th>
                        <th>Mode</th>
                        <th>Référence</th>
                        <th class="num">Montant</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="reglement" items="${reglements}">
                        <tr>
                            <td><fmt:formatDate value="${reglement.dateReglement}" pattern="dd/MM/yyyy"/></td>
                            <td class="mono">
                                <a href="${ctx}/app/factures?action=detail&amp;id=${reglement.idFacture}">
                                    <c:out value="${reglement.factureNumero}"/>
                                </a>
                            </td>
                            <td><c:out value="${reglement.clientNom}"/></td>
                            <td><c:out value="${reglement.modeLibelle}"/></td>
                            <td class="mono"><c:out value="${reglement.reference}"/></td>
                            <td class="num"><strong><fmt:formatNumber value="${reglement.montant}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
