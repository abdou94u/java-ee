<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Fiche client"/>
<c:set var="pageSubtitle" value="Historique commercial du client"/>
<c:set var="activeMenu" value="clients"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="entete-doc">
        <div>
            <h2><c:out value="${client.raisonSociale}"/></h2>
            <div class="muted">
                <c:out value="${client.adresse}"/>
                <c:if test="${not empty client.telephone}"> &middot; <c:out value="${client.telephone}"/></c:if>
                <c:if test="${not empty client.email}"> &middot; <c:out value="${client.email}"/></c:if>
            </div>
            <div class="muted petit" style="margin-top:6px;">
                Identifiant fiscal : <span class="mono"><c:out value="${client.identifiantFiscal}"/></span>
            </div>
        </div>
        <div class="barre-actions">
            <c:choose>
                <c:when test="${client.actif}">
                    <span class="badge badge-vert">Client actif</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-gris">Client inactif</span>
                </c:otherwise>
            </c:choose>
            <a class="btn btn-secondaire btn-petit" href="${ctx}/app/clients?action=form&amp;id=${client.idClient}">Modifier</a>
            <form method="post" action="${ctx}/app/clients" style="display:inline;">
                <input type="hidden" name="action" value="${client.actif ? 'desactiver' : 'activer'}">
                <input type="hidden" name="id" value="${client.idClient}">
                <button type="submit" class="btn btn-secondaire btn-petit">${client.actif ? 'Désactiver' : 'Réactiver'}</button>
            </form>
            <form method="post" action="${ctx}/app/clients" style="display:inline;"
                  onsubmit="return confirm('Supprimer ce client ? La suppression est refusée si un historique existe.');">
                <input type="hidden" name="action" value="supprimer">
                <input type="hidden" name="id" value="${client.idClient}">
                <button type="submit" class="btn btn-danger btn-petit">Supprimer</button>
            </form>
        </div>
    </div>

    <div class="stats" style="margin-bottom:0;">
        <div class="stat">
            <div class="stat-label">Commandes</div>
            <div class="stat-valeur">${client.nombreCommandes}</div>
            <div class="stat-note">Total commandé :
                <fmt:formatNumber value="${totalCommande}" minFractionDigits="2" maxFractionDigits="2"/></div>
        </div>
        <div class="stat">
            <div class="stat-label">Factures</div>
            <div class="stat-valeur">${client.nombreFactures}</div>
            <div class="stat-note">Total facturé :
                <fmt:formatNumber value="${totalFacture}" minFractionDigits="2" maxFractionDigits="2"/></div>
        </div>
        <div class="stat">
            <div class="stat-label">Reste à payer</div>
            <div class="stat-valeur petit"><fmt:formatNumber value="${resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/></div>
            <div class="stat-note">sur l'ensemble des factures</div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Historique des commandes</h2>
            <p>Toutes les commandes rattachées à ce client.</p>
        </div>
        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
            <a class="btn btn-secondaire btn-petit" href="${ctx}/app/commandes?action=form">+ Nouvelle commande</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty commandes}">
            <div class="empty">Aucune commande pour ce client.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Date</th>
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
                            <td class="num"><fmt:formatNumber value="${commande.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></td>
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

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Historique des factures</h2>
            <p>Factures émises et état des règlements.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty factures}">
            <div class="empty">Aucune facture pour ce client.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Date</th>
                        <th class="num">Montant TTC</th>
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
                            <td class="num"><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></td>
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

<p><a class="lien-retour" href="${ctx}/app/clients">&larr; Retour au répertoire clients</a></p>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
