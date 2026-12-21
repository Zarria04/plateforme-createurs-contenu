<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Createurs"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Parcourir les createurs</h1>
<form method="get" action="${ctx}/explore" class="filters">
    <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Rechercher un createur...">
    <button class="btn" type="submit">Rechercher</button>
</form>
<div class="grid">
    <c:forEach var="cr" items="${creators}">
        <a class="card creator-card" href="${ctx}/explore/creator?id=${cr.id}">
            <div class="avatar">${fn:toUpperCase(fn:substring(cr.username, 0, 1))}</div>
            <h3>${fn:escapeXml(cr.username)}</h3>
            <p class="muted">${fn:escapeXml(cr.bio)}</p>
        </a>
    </c:forEach>
</div>
<c:if test="${empty creators}"><p class="muted">Aucun createur ne correspond a votre recherche.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
