<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="recherche" class="com.commercial.model.Recherche" scope="request"/>
<jsp:setProperty name="recherche" property="*"/>
<c:set var="vTexte"><jsp:getProperty name="recherche" property="texte"/></c:set>
<c:set var="vDateMin"><jsp:getProperty name="recherche" property="dateMin"/></c:set>
<c:set var="vDateMax"><jsp:getProperty name="recherche" property="dateMax"/></c:set>
<c:set var="pageTitle" value="Commandes"/>
<c:set var="pageSubtitle" value="Suivi du cycle de vente, de la saisie à la livraison"/>
<c:set var="activeMenu" value="commandes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Registre des commandes</h2>
            <p>Recherche par numéro, client, date ou statut.</p>
        </div>
        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
            <a class="btn btn-primaire" href="${ctx}/app/commandes?action=form">+ Nouvelle commande</a>
        </c:if>
    </div>

    <form method="get" action="${ctx}/app/commandes" class="filtres" style="margin-bottom:18px;">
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
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous les statuts</option>
                <option value="BROUILLON" ${recherche.statut == 'BROUILLON' ? 'selected' : ''}>Brouillon</option>
                <option value="VALIDEE" ${recherche.statut == 'VALIDEE' ? 'selected' : ''}>Validée</option>
                <option value="PARTIELLEMENT_LIVREE" ${recherche.statut == 'PARTIELLEMENT_LIVREE' ? 'selected' : ''}>Partiellement livrée</option>
                <option value="LIVREE" ${recherche.statut == 'LIVREE' ? 'selected' : ''}>Livrée</option>
                <option value="ANNULEE" ${recherche.statut == 'ANNULEE' ? 'selected' : ''}>Annulée</option>
            </select>
        </div>
        <div class="champ">
            <label for="dateMin">Du</label>
            <input type="date" id="dateMin" name="dateMin" value="<c:out value='${vDateMin}'/>">
        </div>
        <div class="champ">
            <label for="dateMax">Au</label>
            <input type="date" id="dateMax" name="dateMax" value="<c:out value='${vDateMax}'/>">
        </div>
        <div class="champ">
            <label>&nbsp;</label>
            <button class="btn btn-secondaire" type="submit">Filtrer</button>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty commandes}">
            <div class="empty">Aucune commande ne correspond aux critères.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Date</th>
                        <th>Client</th>
                        <th class="num">Montant HT</th>
                        <th class="num">TVA</th>
                        <th class="num">Montant TTC</th>
                        <th>Statut</th>
                        <th class="texte-droit"></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="commande" items="${commandes}">
                        <tr>
                            <td class="mono"><c:out value="${commande.numero}"/></td>
                            <td><fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${commande.client.raisonSociale}"/></td>
                            <td class="num"><fmt:formatNumber value="${commande.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${commande.montantTva}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><strong><fmt:formatNumber value="${commande.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                            <td><span class="${commande.statutCss}"><c:out value="${commande.statutLibelle}"/></span></td>
                            <td class="texte-droit">
                                <a class="btn-lien" href="${ctx}/app/commandes?action=detail&amp;id=${commande.idCommande}">Détail</a>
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
