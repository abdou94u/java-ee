<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Produits et stock"/>
<c:set var="pageSubtitle" value="Catalogue, prix, TVA et disponibilité"/>
<c:set var="activeMenu" value="produits"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Catalogue produits</h2>
            <p>Recherche par référence ou désignation. Le stock est décrémenté à chaque livraison.</p>
        </div>
        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
            <a class="btn btn-primaire" href="${ctx}/app/produits?action=form">+ Nouveau produit</a>
        </c:if>
    </div>

    <form method="get" action="${ctx}/app/produits" class="filtres" style="margin-bottom:18px;">
        <div class="champ">
            <label for="texte">Recherche</label>
            <input type="text" id="texte" name="texte" value="<c:out value='${param.texte}'/>"
                   placeholder="Référence ou désignation">
        </div>
        <div class="champ">
            <label>&nbsp;</label>
            <button class="btn btn-secondaire" type="submit">Rechercher</button>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty produits}">
            <div class="empty">Aucun produit ne correspond à la recherche.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Désignation</th>
                        <th class="num">Prix HT</th>
                        <th class="num">TVA</th>
                        <th class="num">Stock</th>
                        <th>Statut</th>
                        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
                            <th class="texte-droit">Actions</th>
                        </c:if>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="produit" items="${produits}">
                        <tr>
                            <td class="mono"><c:out value="${produit.reference}"/></td>
                            <td><strong><c:out value="${produit.designation}"/></strong></td>
                            <td class="num"><fmt:formatNumber value="${produit.prixHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${produit.tauxTva}" minFractionDigits="2" maxFractionDigits="2"/> %</td>
                            <td class="num">
                                <span class="badge ${produit.stockFaible ? 'badge-rouge' : 'badge-vert'}">
                                    ${produit.quantiteStock}
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${produit.actif}"><span class="badge badge-vert">Actif</span></c:when>
                                    <c:otherwise><span class="badge badge-gris">Inactif</span></c:otherwise>
                                </c:choose>
                            </td>
                            <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
                                <td class="texte-droit">
                                    <div class="actions-cellules" style="justify-content:flex-end;">
                                        <a class="btn-lien" href="${ctx}/app/produits?action=form&amp;id=${produit.idProduit}">Modifier</a>
                                        <form method="post" action="${ctx}/app/produits" style="display:inline;">
                                            <input type="hidden" name="action" value="${produit.actif ? 'desactiver' : 'activer'}">
                                            <input type="hidden" name="id" value="${produit.idProduit}">
                                            <button type="submit" class="btn-lien ${produit.actif ? 'danger' : ''}">
                                                ${produit.actif ? 'Désactiver' : 'Activer'}
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </c:if>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
