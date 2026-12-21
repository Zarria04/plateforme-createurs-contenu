<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Mes plans"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Mes plans d'abonnement</h1><a class="btn" href="${ctx}/creator/plans/new">+ Nouveau plan</a></div>
<table class="table">
    <thead><tr><th>Niveau</th><th>Nom</th><th>Prix mensuel</th><th>Avantages</th><th>Etat</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${plans}">
        <tr class="${p.active ? '' : 'muted'}">
            <td>${p.tierLevel}</td>
            <td>${fn:escapeXml(p.name)}</td>
            <td>${fmtx.money(p.monthlyPrice)}</td>
            <td class="pre">${fn:escapeXml(p.benefits)}</td>
            <td><span class="badge badge-${p.active ? 'ok' : 'off'}">${p.active ? 'Actif' : 'Archive'}</span></td>
            <td class="actions-cell">
                <c:if test="${p.active}">
                <a class="btn btn-small btn-ghost" href="${ctx}/creator/plans/edit?id=${p.id}">Modifier</a>
                <form method="post" action="${ctx}/creator/plans/delete" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="id" value="${p.id}">
                    <button class="btn btn-small btn-danger" type="submit" onclick="return confirm('Supprimer ce plan ? S\'il a des abonnes, il sera archive.')">Supprimer</button>
                </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<c:if test="${empty plans}"><p class="muted">Aucun plan. Creez votre premier plan pour recevoir des abonnements.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
