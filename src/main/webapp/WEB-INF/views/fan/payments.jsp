<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Mes paiements"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Historique de mes paiements</h1>
<table class="table">
    <thead><tr><th>Date</th><th>Type</th><th>Createur</th><th>Montant</th><th>Statut</th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${payments}">
        <tr>
            <td>${fmtx.date(p.paidAt)}</td>
            <td>${p.type == 'TIP' ? 'Pourboire' : 'Abonnement'}</td>
            <td>${fn:escapeXml(p.beneficiary.username)}</td>
            <td>${fmtx.money(p.amount)}</td>
            <td><span class="badge badge-${p.status == 'COMPLETED' ? 'ok' : 'off'}">${p.status}</span></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<c:if test="${empty payments}"><p class="muted">Aucun paiement.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
