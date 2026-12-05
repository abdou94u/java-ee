<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="recherche" class="com.commercial.model.Recherche" scope="request"/>
<jsp:setProperty name="recherche" property="*"/>
<c:set var="vTexte"><jsp:getProperty name="recherche" property="texte"/></c:set>
<c:set var="pageTitle" value="Factures"/>
<c:set var="pageSubtitle" value="Facturation des livraisons et suivi des règlements"/>
<c:set var="activeMenu" value="factures"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Registre des factures</h2>
            <p>Recherche par numéro, client ou statut de règlement.</p>
        </div>
        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMPTABLE'}">
            <a class="btn btn-primaire" href="${ctx}/app/factures?action=form">+ Établir une facture</a>
        </c:if>
    </div>

    <form method="get" action="${ctx}/app/factures" class="filtres" style="margin-bottom:18px;">
        <div class="champ">
            <label for="texte">Numéro / client</label>
            <input type="text" id="texte" name="texte" value="<c:out value='${vTexte}'/>">
        </div>
        <div class="champ">
            <label for="clientId">Client</label>
            <select id="clientId" name="clientId">
                <option value="">Tous les clients</option>
                <c:forEach var="client" items="${clients}">
                    <option value="${client.idClient}" ${recherche.clientId == client.idClient ? 'selected' : ''}>
                        <c:out value="${client.raisonSociale}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="champ">
            <label for="statutFacture">Statut</label>
            <select id="statutFacture" name="statut">
                <option value="">Tous les statuts</option>
                <option value="NON_REGLEE" ${recherche.statut == 'NON_REGLEE' ? 'selected' : ''}>Non réglée</option>
                <option value="PARTIELLEMENT_REGLEE" ${recherche.statut == 'PARTIELLEMENT_REGLEE' ? 'selected' : ''}>Partiellement réglée</option>
                <option value="REGLEE" ${recherche.statut == 'REGLEE' ? 'selected' : ''}>Réglée</option>
            </select>
        </div>
        <div class="champ">
            <label>&nbsp;</label>
            <button class="btn btn-secondaire" type="submit">Filtrer</button>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty factures}">
            <div class="empty">Aucune facture ne correspond aux critères.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Date</th>
                        <th>Client</th>
                        <th class="num">Total HT</th>
                        <th class="num">TVA</th>
                        <th class="num">Total TTC</th>
                        <th class="num">Réglé</th>
                        <th class="num">Reste</th>
                        <th>Statut</th>
                        <th class="texte-droit"></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="facture" items="${factures}">
                        <tr>
                            <td class="mono"><c:out value="${facture.numero}"/></td>
                            <td><fmt:formatDate value="${facture.dateFacture}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${facture.client.raisonSociale}"/></td>
                            <td class="num"><fmt:formatNumber value="${facture.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${facture.montantTva}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><strong><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                            <td class="num"><fmt:formatNumber value="${facture.montantRegle}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${facture.resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td><span class="${facture.statutCss}"><c:out value="${facture.statutLibelle}"/></span></td>
                            <td class="texte-droit">
                                <a class="btn-lien" href="${ctx}/app/factures?action=detail&amp;id=${facture.idFacture}">Détail</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
