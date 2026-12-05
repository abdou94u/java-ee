<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Utilisateurs"/>
<c:set var="pageSubtitle" value="Comptes, rôles et droits d'accès"/>
<c:set var="activeMenu" value="utilisateurs"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Comptes utilisateurs</h2>
            <p>Un utilisateur possède un rôle unique déterminant ses accès.</p>
        </div>
        <a class="btn btn-primaire" href="${ctx}/app/utilisateurs?action=form">+ Nouveau compte</a>
    </div>

    <div class="tableau">
        <table>
            <thead>
            <tr>
                <th>Nom</th>
                <th>E-mail</th>
                <th>Rôle</th>
                <th>Statut</th>
                <th class="texte-droit">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="compte" items="${comptes}">
                <tr>
                    <td><strong><c:out value="${compte.nomComplet}"/></strong></td>
                    <td class="mono"><c:out value="${compte.email}"/></td>
                    <td><span class="badge badge-bleu"><c:out value="${compte.roleLibelle}"/></span></td>
                    <td>
                        <c:choose>
                            <c:when test="${compte.actif}"><span class="badge badge-vert">Actif</span></c:when>
                            <c:otherwise><span class="badge badge-gris">Désactivé</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="texte-droit">
                        <div class="actions-cellules" style="justify-content:flex-end;">
                            <a class="btn-lien" href="${ctx}/app/utilisateurs?action=form&amp;id=${compte.idUtilisateur}">Modifier</a>
                            <form method="post" action="${ctx}/app/utilisateurs" style="display:inline;">
                                <input type="hidden" name="action" value="${compte.actif ? 'desactiver' : 'activer'}">
                                <input type="hidden" name="id" value="${compte.idUtilisateur}">
                                <button type="submit" class="btn-lien ${compte.actif ? 'danger' : ''}">
                                    ${compte.actif ? 'Désactiver' : 'Activer'}
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Droits par profil</h2>
            <p>Rappel des autorisations appliquées par le filtre d'accès.</p>
        </div>
    </div>
    <div class="tableau">
        <table>
            <thead>
            <tr>
                <th>Profil</th>
                <th>Modules autorisés</th>
            </tr>
            </thead>
            <tbody>
            <tr>
                <td><span class="badge badge-bleu">Administrateur</span></td>
                <td>Utilisateurs, clients, produits, commandes, livraisons, factures, règlements</td>
            </tr>
            <tr>
                <td><span class="badge badge-bleu">Commercial</span></td>
                <td>Clients, produits, commandes (création et validation)</td>
            </tr>
            <tr>
                <td><span class="badge badge-bleu">Gestionnaire / magasinier</span></td>
                <td>Produits (consultation), commandes (consultation), bons de livraison et stock</td>
            </tr>
            <tr>
                <td><span class="badge badge-bleu">Comptable</span></td>
                <td>Factures et règlements</td>
            </tr>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
