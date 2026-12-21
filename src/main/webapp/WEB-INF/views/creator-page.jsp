<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="${creator.username}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="profile-head card">
    <div class="avatar big">${fn:toUpperCase(fn:substring(creator.username, 0, 1))}</div>
    <div>
        <h1>${fn:escapeXml(creator.username)}</h1>
        <p class="muted">${fn:escapeXml(creator.bio)}</p>
    </div>
</section>

<h2>Plans d'abonnement</h2>
<div class="grid">
    <c:forEach var="p" items="${plans}">
        <div class="card plan-card">
            <span class="badge">Niveau ${p.tierLevel}</span>
            <h3>${fn:escapeXml(p.name)}</h3>
            <p class="price">${fmtx.money(p.monthlyPrice)} <small>/ mois</small></p>
            <p class="muted pre">${fn:escapeXml(p.benefits)}</p>
            <c:choose>
                <c:when test="${activePlanIds.contains(p.id)}"><span class="badge badge-ok">Abonnement actif</span></c:when>
                <c:when test="${me.role == 'FAN'}"><a class="btn" href="${ctx}/fan/subscribe?planId=${p.id}">S'abonner</a></c:when>
                <c:when test="${empty me}"><a class="btn" href="${ctx}/login?next=/explore/creator?id=${creator.id}">Se connecter pour s'abonner</a></c:when>
            </c:choose>
        </div>
    </c:forEach>
    <c:if test="${empty plans}"><p class="muted">Ce createur ne propose pas encore de plan.</p></c:if>
</div>

<c:if test="${me.role == 'FAN'}">
<section class="card">
    <h2>Envoyer un pourboire</h2>
    <form method="post" action="${ctx}/fan/tip" class="form inline-form">
        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
        <input type="hidden" name="creatorId" value="${creator.id}">
        <label>Montant (MAD) <input type="number" name="amount" min="5" max="5000" step="0.01" value="20" required></label>
        <label class="grow">Message (facultatif) <input type="text" name="message" maxlength="300"></label>
        <button class="btn" type="submit">Envoyer (paiement simule)</button>
    </form>
    <p class="muted small">La plateforme preleve une commission de ${fmtx.percent(applicationScope.commissionRate)} ; le reste est verse au createur.</p>
</section>
</c:if>

<h2>Contenus</h2>
<form method="get" action="${ctx}/explore/creator" class="filters">
    <input type="hidden" name="id" value="${creator.id}">
    <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Rechercher un titre...">
    <select name="type">
        <option value="">Tous les types</option>
        <c:forEach var="t" items="${types}">
            <option value="${t}" ${t == selectedType ? 'selected' : ''}>${t}</option>
        </c:forEach>
    </select>
    <button class="btn" type="submit">Filtrer</button>
</form>
<div class="grid">
    <c:forEach var="ct" items="${contents}">
        <a class="card content-card ${accessible.contains(ct.id) ? '' : 'locked'}" href="${ctx}/watch?id=${ct.id}">
            <span class="badge badge-${ct.type}">${ct.type}</span>
            <c:if test="${ct.premium}"><span class="badge badge-premium">Premium · niv. ${ct.minTierLevel}</span></c:if>
            <c:if test="${not accessible.contains(ct.id)}"><span class="badge badge-lock">Verrouille</span></c:if>
            <h3>${fn:escapeXml(ct.title)}</h3>
            <p class="muted">${fmtx.date(ct.publishedAt)}</p>
        </a>
    </c:forEach>
</div>
<c:if test="${empty contents}"><p class="muted">Aucun contenu.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
