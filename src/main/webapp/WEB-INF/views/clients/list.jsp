<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Clients"/>
<c:set var="pageSubtitle" value="Fiches clients, historique et statut"/>
<c:set var="activeMenu" value="clients"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Répertoire clients</h2>
            <p>Recherche par raison sociale, e-mail, téléphone ou identifiant fiscal.</p>
        </div>
        <a class="btn btn-primaire" href="${ctx}/app/clients?action=form">+ Nouveau client</a>
    </div>

    <form method="get" action="${ctx}/app/clients" class="filtres" style="margin-bottom:18px;">
        <div class="champ">
            <label for="texte">Recherche</label>
            <input type="text" id="texte" name="texte" value="<c:out value='${param.texte}'/>"
                   placeholder="Nom, e-mail, téléphone...">
        </div>
        <div class="champ">
            <label>&nbsp;</label>
            <button class="btn btn-secondaire" type="submit">Rechercher</button>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty clients}">
            <div class="empty">Aucun client ne correspond à la recherche.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Raison sociale</th>
                        <th>Contact</th>
                        <th>Identifiant fiscal</th>
                        <th class="centre">Commandes</th>
                        <th class="centre">Factures</th>
                        <th>Statut</th>
                        <th class="texte-droit">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="client" items="${clients}">
                        <tr>
                            <td>
                                <a href="${ctx}/app/clients?action=detail&amp;id=${client.idClient}">
                                    <strong><c:out value="${client.raisonSociale}"/></strong>
                                </a>
                                <c:if test="${not empty client.adresse}">
                                    <div class="muted petit"><c:out value="${client.adresse}"/></div>
                                </c:if>
                            </td>
                            <td>
                                <c:if test="${not empty client.telephone}">
                                    <div><c:out value="${client.telephone}"/></div>
                                </c:if>
                                <c:if test="${not empty client.email}">
                                    <div class="muted petit"><c:out value="${client.email}"/></div>
                                </c:if>
                            </td>
                            <td class="mono"><c:out value="${client.identifiantFiscal}"/></td>
                            <td class="centre">${client.nombreCommandes}</td>
                            <td class="centre">${client.nombreFactures}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${client.actif}">
                                        <span class="badge badge-vert">Actif</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-gris">Inactif</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="texte-droit">
                                <div class="actions-cellules" style="justify-content:flex-end;">
                                    <a class="btn-lien" href="${ctx}/app/clients?action=detail&amp;id=${client.idClient}">Détail</a>
                                    <a class="btn-lien" href="${ctx}/app/clients?action=form&amp;id=${client.idClient}">Modifier</a>
                                    <form method="post" action="${ctx}/app/clients" style="display:inline;">
                                        <input type="hidden" name="action" value="${client.actif ? 'desactiver' : 'activer'}">
                                        <input type="hidden" name="id" value="${client.idClient}">
                                        <button type="submit" class="btn-lien ${client.actif ? 'danger' : ''}">
                                            ${client.actif ? 'Désactiver' : 'Activer'}
                                        </button>
                                    </form>
                                </div>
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
