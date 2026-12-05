<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Commande"/>
<c:set var="pageSubtitle" value="Détail, lignes et suivi du traitement"/>
<c:set var="activeMenu" value="commandes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:set var="gestionnaire" value="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}"/>

<div class="card">
    <div class="entete-doc">
        <div>
            <h2>Commande <span class="num-doc"><c:out value="${commande.numero}"/></span></h2>
            <div class="muted">
                Établie le <fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/>
                par <c:out value="${commande.utilisateur.nomComplet}"/>
            </div>
            <div style="margin-top:7px;">
                <span class="${commande.statutCss}"><c:out value="${commande.statutLibelle}"/></span>
            </div>
        </div>
        <div class="barre-actions">
            <c:if test="${commande.statut == 'BROUILLON' && gestionnaire}">
                <form method="post" action="${ctx}/app/commandes" style="display:inline;"
                      onsubmit="return confirm('Valider définitivement cette commande ?');">
                    <input type="hidden" name="action" value="valider">
                    <input type="hidden" name="id" value="${commande.idCommande}">
                    <button type="submit" class="btn btn-vert">Valider la commande</button>
                </form>
                <form method="post" action="${ctx}/app/commandes" style="display:inline;"
                      onsubmit="return confirm('Annuler cette commande ?');">
                    <input type="hidden" name="action" value="annuler">
                    <input type="hidden" name="id" value="${commande.idCommande}">
                    <button type="submit" class="btn btn-danger">Annuler</button>
                </form>
            </c:if>

            <c:if test="${(commande.statut == 'VALIDEE' || commande.statut == 'PARTIELLEMENT_LIVREE')
                          && (utilisateur.role == 'ADMIN' || utilisateur.role == 'MAGASINIER')}">
                <a class="btn btn-primaire" href="${ctx}/app/livraisons?action=form&amp;commandeId=${commande.idCommande}">
                    Créer un bon de livraison
                </a>
            </c:if>

            <a class="btn btn-secondaire" href="${ctx}/app/commandes">&larr; Liste</a>
        </div>
    </div>

    <div class="meta-grid">
        <div>
            <div class="meta-label">Client</div>
            <div class="meta-valeur">
                <c:choose>
                    <c:when test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
                        <a href="${ctx}/app/clients?action=detail&amp;id=${commande.client.idClient}">
                            <c:out value="${commande.client.raisonSociale}"/>
                        </a>
                    </c:when>
                    <c:otherwise>
                        <c:out value="${commande.client.raisonSociale}"/>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="muted petit"><c:out value="${commande.client.adresse}"/></div>
        </div>
        <div>
            <div class="meta-label">Contact</div>
            <div class="meta-valeur"><c:out value="${commande.client.telephone}"/></div>
            <div class="muted petit"><c:out value="${commande.client.email}"/></div>
        </div>
        <div>
            <div class="meta-label">Identifiant fiscal</div>
            <div class="meta-valeur mono"><c:out value="${commande.client.identifiantFiscal}"/></div>
        </div>
        <div>
            <div class="meta-label">Nombre de lignes</div>
            <div class="meta-valeur">${commande.nombreLignes}</div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Lignes de commande</h2>
            <p>Le prix unitaire et le taux de TVA sont conservés dans le document.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty commande.lignes}">
            <div class="empty">Cette commande ne contient encore aucune ligne.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Désignation</th>
                        <th class="num">Quantité</th>
                        <th class="num">Prix unitaire HT</th>
                        <th class="num">TVA</th>
                        <th class="num">Montant HT</th>
                        <th class="num">Livré</th>
                        <th class="num">Reste à livrer</th>
                        <c:if test="${commande.statut == 'BROUILLON' && gestionnaire}">
                            <th></th>
                        </c:if>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="ligne" items="${commande.lignes}">
                        <tr>
                            <td class="mono"><c:out value="${ligne.reference}"/></td>
                            <td><c:out value="${ligne.designation}"/></td>
                            <td class="num">${ligne.quantite}</td>
                            <td class="num"><fmt:formatNumber value="${ligne.prixUnitaireHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${ligne.tauxTva}" minFractionDigits="2" maxFractionDigits="2"/> %</td>
                            <td class="num"><fmt:formatNumber value="${ligne.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num">${ligne.quantiteLivree}</td>
                            <td class="num">
                                <c:choose>
                                    <c:when test="${ligne.resteALivrer > 0}">
                                        <span class="badge badge-orange">${ligne.resteALivrer}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-vert">0</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <c:if test="${commande.statut == 'BROUILLON' && gestionnaire}">
                                <td class="texte-droit">
                                    <form method="post" action="${ctx}/app/commandes" style="display:inline;"
                                          onsubmit="return confirm('Supprimer cette ligne ?');">
                                        <input type="hidden" name="action" value="supprimerLigne">
                                        <input type="hidden" name="idCommande" value="${commande.idCommande}">
                                        <input type="hidden" name="idLigne" value="${ligne.idLigne}">
                                        <button type="submit" class="btn-lien danger">Supprimer</button>
                                    </form>
                                </td>
                            </c:if>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="bloc-total">
                <div class="resume">
                    <div class="ligne">
                        <span class="cle">Total HT</span>
                        <span><fmt:formatNumber value="${commande.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                    <div class="ligne">
                        <span class="cle">TVA</span>
                        <span><fmt:formatNumber value="${commande.montantTva}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                    <div class="ligne total">
                        <span class="cle">Total TTC</span>
                        <span><fmt:formatNumber value="${commande.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${commande.statut == 'BROUILLON' && gestionnaire}">
        <div class="separateur"></div>
        <h3 style="font-size:14px;margin:0 0 12px;">Ajouter une ligne</h3>

        <c:choose>
            <c:when test="${empty produits}">
                <div class="empty">Aucun produit actif disponible.</div>
            </c:when>
            <c:otherwise>
                <form method="post" action="${ctx}/app/commandes" class="formulaire">
                    <input type="hidden" name="action" value="ajouterLigne">
                    <input type="hidden" name="idCommande" value="${commande.idCommande}">

                    <div class="filtres">
                        <div class="champ" style="grid-column: span 2;">
                            <label for="produitLigne">Produit</label>
                            <select id="produitLigne" name="produitId" required>
                                <option value="">-- Sélectionner un produit --</option>
                                <c:forEach var="produit" items="${produits}">
                                    <option value="${produit.idProduit}"
                                            data-prix="${produit.prixHt}"
                                            data-stock="${produit.quantiteStock}">
                                        <c:out value="${produit.reference}"/> - <c:out value="${produit.designation}"/>
                                        (<fmt:formatNumber value="${produit.prixHt}" minFractionDigits="2" maxFractionDigits="2"/> HT)
                                    </option>
                                </c:forEach>
                            </select>
                            <span class="aide" id="stockInfo"></span>
                        </div>
                        <div class="champ">
                            <label for="quantite">Quantité</label>
                            <input type="number" id="quantite" name="quantite" min="1" step="1" value="1" required>
                        </div>
                        <div class="champ">
                            <label for="prixLigne">Prix unitaire HT</label>
                            <input type="number" id="prixLigne" name="prix" min="0" step="0.01"
                                   placeholder="Prix catalogue">
                            <span class="aide">Laisser vide pour utiliser le prix du catalogue.</span>
                        </div>
                        <div class="champ">
                            <label>&nbsp;</label>
                            <button type="submit" class="btn btn-secondaire">Ajouter la ligne</button>
                        </div>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </c:if>
</div>

<c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'MAGASINIER'}">
    <div class="card">
        <div class="card-titre">
            <div>
                <h2>Bons de livraison</h2>
                <p>Livraisons déjà effectuées pour cette commande.</p>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty bons}">
                <div class="empty">Aucun bon de livraison émis.</div>
            </c:when>
            <c:otherwise>
                <div class="tableau">
                    <table>
                        <thead>
                        <tr>
                            <th>Numéro</th>
                            <th>Date</th>
                            <th class="centre">Quantité livrée</th>
                            <th>Facturation</th>
                            <th class="texte-droit"></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="bon" items="${bons}">
                            <tr>
                                <td class="mono"><c:out value="${bon.numero}"/></td>
                                <td><fmt:formatDate value="${bon.dateBl}" pattern="dd/MM/yyyy"/></td>
                                <td class="centre">${bon.totalQuantite}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${bon.facture}"><span class="badge badge-vert">Facturé</span></c:when>
                                        <c:otherwise><span class="badge badge-orange">À facturer</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="texte-droit">
                                    <a class="btn-lien" href="${ctx}/app/livraisons?action=detail&amp;id=${bon.idBl}">Détail</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</c:if>

<c:if test="${utilisateur.role == 'ADMIN'}">
    <div class="card">
        <div class="card-titre">
            <div>
                <h2>Factures liées</h2>
                <p>Factures émises à partir des livraisons de cette commande.</p>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty factures}">
                <div class="empty">Aucune facture pour cette commande.</div>
            </c:when>
            <c:otherwise>
                <div class="tableau">
                    <table>
                        <thead>
                        <tr>
                            <th>Numéro</th>
                            <th>Date</th>
                            <th class="num">Montant TTC</th>
                            <th class="num">Reste à payer</th>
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
</c:if>

<script>
    (function () {
        var select = document.getElementById('produitLigne');
        if (!select) {
            return;
        }
        select.addEventListener('change', function () {
            var option = select.options[select.selectedIndex];
            var prix = document.getElementById('prixLigne');
            var info = document.getElementById('stockInfo');
            if (!option || !option.value) {
                return;
            }
            if (prix) {
                prix.value = option.getAttribute('data-prix');
            }
            if (info) {
                info.textContent = 'Stock disponible : ' + option.getAttribute('data-stock') + ' unité(s).';
            }
        });
    })();
</script>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
