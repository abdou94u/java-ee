<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Préparer une livraison"/>
<c:set var="pageSubtitle" value="Saisie des quantités effectivement livrées"/>
<c:set var="activeMenu" value="livraisons"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:choose>
    <c:when test="${empty commande}">
        <div class="card">
            <div class="card-titre">
                <div>
                    <h2>Sélectionner une commande</h2>
                    <p>Le bon de livraison est établi à partir d'une commande validée.</p>
                </div>
                <a class="btn btn-secondaire" href="${ctx}/app/livraisons">&larr; Retour</a>
            </div>

            <c:choose>
                <c:when test="${empty commandesALivrer}">
                    <div class="empty">Aucune commande validée en attente de livraison.</div>
                </c:when>
                <c:otherwise>
                    <form method="get" action="${ctx}/app/livraisons" class="filtres">
                        <input type="hidden" name="action" value="form">
                        <div class="champ" style="grid-column: span 2;">
                            <label for="commandeId">Commande</label>
                            <select id="commandeId" name="commandeId" required>
                                <option value="">-- Sélectionner une commande --</option>
                                <c:forEach var="cmd" items="${commandesALivrer}">
                                    <option value="${cmd.idCommande}">
                                        <c:out value="${cmd.numero}"/> -
                                        <c:out value="${cmd.client.raisonSociale}"/>
                                        (<fmt:formatDate value="${cmd.dateCommande}" pattern="dd/MM/yyyy"/>)
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="champ">
                            <label>&nbsp;</label>
                            <button type="submit" class="btn btn-primaire">Continuer</button>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </c:when>

    <c:otherwise>
        <div class="card">
            <div class="entete-doc">
                <div>
                    <h2>Bon de livraison</h2>
                    <div class="muted">
                        Commande <span class="mono"><c:out value="${commande.numero}"/></span>
                        du <fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/>
                    </div>
                    <div style="margin-top:7px;">
                        <span class="${commande.statutCss}"><c:out value="${commande.statutLibelle}"/></span>
                    </div>
                </div>
                <div class="meta-grid" style="min-width:280px;">
                    <div>
                        <div class="meta-label">Client</div>
                        <div class="meta-valeur"><c:out value="${commande.client.raisonSociale}"/></div>
                        <div class="muted petit"><c:out value="${commande.client.adresse}"/></div>
                    </div>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty commande.lignes}">
                    <div class="empty">Cette commande ne contient aucune ligne.</div>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${ctx}/app/livraisons" class="formulaire">
                        <input type="hidden" name="action" value="creer">
                        <input type="hidden" name="commandeId" value="${commande.idCommande}">

                        <div class="champ" style="max-width:260px;">
                            <label for="dateBl">Date du bon de livraison <span class="obligatoire">*</span></label>
                            <input type="date" id="dateBl" name="dateBl" required value="${dateAujourdhui}">
                        </div>

                        <div class="tableau">
                            <table>
                                <thead>
                                <tr>
                                    <th>Produit</th>
                                    <th class="num">Commandé</th>
                                    <th class="num">Déjà livré</th>
                                    <th class="num">Reste</th>
                                    <th class="num">Stock</th>
                                    <th class="num">Quantité livrée</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="ligne" items="${commande.lignes}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${ligne.designation}"/></strong>
                                            <div class="muted petit mono"><c:out value="${ligne.reference}"/></div>
                                        </td>
                                        <td class="num">${ligne.quantite}</td>
                                        <td class="num">${ligne.quantiteLivree}</td>
                                        <td class="num">
                                            <span class="badge ${ligne.resteALivrer > 0 ? 'badge-orange' : 'badge-vert'}">
                                                ${ligne.resteALivrer}
                                            </span>
                                        </td>
                                        <td class="num">
                                            <span class="badge ${ligne.produit.stockFaible ? 'badge-rouge' : 'badge-gris'}">
                                                ${ligne.produit.quantiteStock}
                                            </span>
                                        </td>
                                        <td class="num">
                                            <input type="number" name="qte_${ligne.idLigne}" min="0"
                                                   max="${ligne.resteALivrer}" step="1" value="0"
                                                   data-max="${ligne.resteALivrer}"
                                                   style="width:105px;text-align:right;padding:7px 9px;border:1px solid #d7dde8;border-radius:8px;"
                                                   ${ligne.resteALivrer == 0 ? 'disabled' : ''}>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <div class="alert alert-info">
                            <span>&#8505;</span>
                            <div>Une quantité supérieure au reste à livrer ou au stock disponible sera refusée.
                                Les quantités laissées à zéro ne seront pas livrées.</div>
                        </div>

                        <div class="barre-actions">
                            <button type="submit" class="btn btn-primaire">Enregistrer le bon de livraison</button>
                            <button type="button" class="btn btn-secondaire" id="toutLivrer">Tout livrer</button>
                            <a class="btn btn-secondaire" href="${ctx}/app/livraisons">Annuler</a>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </c:otherwise>
</c:choose>

<script>
    (function () {
        var bouton = document.getElementById('toutLivrer');
        if (!bouton) {
            return;
        }
        bouton.addEventListener('click', function () {
            document.querySelectorAll('input[data-max]').forEach(function (champ) {
                if (!champ.disabled) {
                    champ.value = champ.getAttribute('data-max');
                }
            });
        });
    })();
</script>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
