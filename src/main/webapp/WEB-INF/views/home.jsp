<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Accueil"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="hero">
    <h1>Soutenez les createurs que vous aimez</h1>
    <p>Abonnements par niveaux, pourboires et contenus exclusifs : CreatorHub relie les createurs a leur communaute.</p>
    <div class="actions">
        <a class="btn" href="${ctx}/explore">Decouvrir les createurs</a>
        <c:if test="${empty me}"><a class="btn btn-ghost" href="${ctx}/register">Devenir createur</a></c:if>
    </div>
</section>

<h2>Createurs a decouvrir</h2>
<div class="grid">
    <c:forEach var="cr" items="${creators}">
        <a class="card creator-card" href="${ctx}/explore/creator?id=${cr.id}">
            <div class="avatar">${fn:toUpperCase(fn:substring(cr.username, 0, 1))}</div>
            <h3>${fn:escapeXml(cr.username)}</h3>
            <p class="muted">${fn:escapeXml(cr.bio)}</p>
        </a>
    </c:forEach>
    <c:if test="${empty creators}"><p class="muted">Aucun createur pour le moment.</p></c:if>
</div>

<h2>Dernieres publications</h2>
<div class="grid">
    <c:forEach var="ct" items="${latest}">
        <a class="card content-card" href="${ctx}/watch?id=${ct.id}">
            <span class="badge badge-${ct.type}">${ct.type}</span>
            <c:if test="${ct.premium}"><span class="badge badge-premium">Premium · niv. ${ct.minTierLevel}</span></c:if>
            <h3>${fn:escapeXml(ct.title)}</h3>
            <p class="muted">par ${fn:escapeXml(ct.creator.username)} · ${fmtx.date(ct.publishedAt)}</p>
        </a>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
