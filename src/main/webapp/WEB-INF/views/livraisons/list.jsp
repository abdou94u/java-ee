<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Bons de livraison"/>
<c:set var="pageSubtitle" value="Livraisons partielles ou complètes et mise à jour du stock"/>
<c:set var="activeMenu" value="livraisons"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Préparer une livraison</h2>
            <p>Seules les commandes validées ou partiellement livrées sont proposées.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty commandesALivrer}">
            <div class="empty">Aucune commande en attente de livraison.</div>
        </c:when>
        <c:otherwise>
            <form method="get" action="${ctx}/app/livraisons" class="filtres">
                <input type="hidden" name="action" value="form">
                <div class="champ" style="grid-column: span 2;">
                    <label for="commandeId">Commande à livrer</label>
                    <select id="commandeId" name="commandeId" required>
                        <option value="">-- Sélectionner une commande --</option>
                        <c:forEach var="commande" items="${commandesALivrer}">
                            <option value="${commande.idCommande}">
                                <c:out value="${commande.numero}"/> -
                                <c:out value="${commande.client.raisonSociale}"/>
                                (<fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/>)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="champ">
                    <label>&nbsp;</label>
                    <button type="submit" class="btn btn-primaire">Préparer le BL</button>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Bons de livraison émis</h2>
            <p>Historique des livraisons et état de facturation.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty bons}">
            <div class="empty">Aucun bon de livraison enregistré.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Date</th>
                        <th>Commande</th>
                        <th>Client</th>
                        <th>Facturation</th>
                        <th class="texte-droit"></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="bon" items="${bons}">
                        <tr>
                            <td class="mono"><c:out value="${bon.numero}"/></td>
                            <td><fmt:formatDate value="${bon.dateBl}" pattern="dd/MM/yyyy"/></td>
                            <td class="mono"><c:out value="${bon.commandeNumero}"/></td>
                            <td><c:out value="${bon.clientNom}"/></td>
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

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
