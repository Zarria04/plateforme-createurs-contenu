<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Mes contenus"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Mes contenus</h1><a class="btn" href="${ctx}/creator/contents/new">+ Nouveau contenu</a></div>
<form method="get" action="${ctx}/creator/contents" class="filters">
    <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Rechercher un titre...">
    <select name="type">
        <option value="">Tous les types</option>
        <c:forEach var="t" items="${types}"><option value="${t}" ${t == selectedType ? 'selected' : ''}>${t}</option></c:forEach>
    </select>
    <button class="btn" type="submit">Filtrer</button>
</form>
<table class="table">
    <thead><tr><th>Titre</th><th>Type</th><th>Visibilite</th><th>Publie le</th><th>Etat</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="ct" items="${contents}">
        <tr>
            <td><a href="${ctx}/watch?id=${ct.id}">${fn:escapeXml(ct.title)}</a></td>
            <td>${ct.type}</td>
            <td>${ct.visibility}<c:if test="${ct.premium}"> (niv. ${ct.minTierLevel})</c:if></td>
            <td>${fmtx.date(ct.publishedAt)}</td>
            <td>${ct.flagged ? '<span class="badge badge-lock">Signale</span>' : ''}</td>
            <td class="actions-cell">
                <a class="btn btn-small btn-ghost" href="${ctx}/creator/contents/edit?id=${ct.id}">Modifier</a>
                <form method="post" action="${ctx}/creator/contents/delete" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="id" value="${ct.id}">
                    <button class="btn btn-small btn-danger" type="submit" onclick="return confirm('Supprimer definitivement ce contenu ?')">Supprimer</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<c:if test="${empty contents}"><p class="muted">Aucun contenu.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
