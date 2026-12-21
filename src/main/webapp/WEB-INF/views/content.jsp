<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="ct" value="${cp.content}"/>
<c:set var="pageTitle" value="${ct.title}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<article class="card">
    <p class="muted"><a href="${ctx}/explore/creator?id=${ct.creator.id}">${fn:escapeXml(ct.creator.username)}</a>
        · ${fmtx.date(ct.publishedAt)} · ${cp.views} vue(s)</p>
    <h1>${fn:escapeXml(ct.title)}</h1>
    <span class="badge badge-${ct.type}">${ct.type}</span>
    <c:if test="${ct.premium}"><span class="badge badge-premium">Premium · niveau ${ct.minTierLevel} minimum</span></c:if>
    <c:if test="${ct.flagged and (me.role == 'ADMIN' or me.id == ct.creator.id)}"><span class="badge badge-lock">Signale</span></c:if>

    <c:choose>
        <c:when test="${cp.accessible}">
            <c:if test="${not empty ct.filePath}">
                <c:set var="media" value="${fn:escapeXml(ct.filePath)}"/>
                <c:set var="safeMedia" value="${fn:startsWith(ct.filePath, 'http://') or fn:startsWith(ct.filePath, 'https://') or fn:startsWith(ct.filePath, '/')}"/>
                <div class="media">
                    <c:choose>
                        <c:when test="${not safeMedia}"><p class="muted">Media : ${media}</p></c:when>
                        <c:when test="${ct.type == 'IMAGE'}"><img src="${media}" alt="${fn:escapeXml(ct.title)}"></c:when>
                        <c:when test="${ct.type == 'VIDEO'}"><video src="${media}" controls></video></c:when>
                        <c:when test="${ct.type == 'AUDIO'}"><audio src="${media}" controls></audio></c:when>
                        <c:otherwise><a href="${media}" rel="noopener" target="_blank">Ouvrir le document joint</a></c:otherwise>
                    </c:choose>
                </div>
            </c:if>
            <div class="content-body pre">${fn:escapeXml(ct.description)}</div>
        </c:when>
        <c:otherwise>
            <div class="paywall">
                <h2>Contenu reserve aux abonnes</h2>
                <p>Ce contenu necessite un abonnement actif de niveau ${ct.minTierLevel} ou plus chez ${fn:escapeXml(ct.creator.username)}.</p>
                <div class="grid">
                    <c:forEach var="p" items="${cp.upgradePlans}">
                        <div class="card plan-card">
                            <h3>${fn:escapeXml(p.name)} <small>(niv. ${p.tierLevel})</small></h3>
                            <p class="price">${fmtx.money(p.monthlyPrice)} <small>/ mois</small></p>
                            <c:choose>
                                <c:when test="${me.role == 'FAN'}"><a class="btn" href="${ctx}/fan/subscribe?planId=${p.id}">S'abonner</a></c:when>
                                <c:when test="${empty me}"><a class="btn" href="${ctx}/login?next=/watch?id=${ct.id}">Se connecter</a></c:when>
                            </c:choose>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${not empty me and me.id != ct.creator.id and not ct.flagged}">
        <form method="post" action="${ctx}/content/report" class="inline right">
            <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
            <input type="hidden" name="id" value="${ct.id}">
            <button class="btn btn-ghost btn-small" type="submit" onclick="return confirm('Signaler ce contenu a la moderation ?')">Signaler</button>
        </form>
    </c:if>
    <c:if test="${me.id == ct.creator.id}">
        <a class="btn btn-ghost btn-small" href="${ctx}/creator/contents/edit?id=${ct.id}">Modifier</a>
    </c:if>
</article>

<c:if test="${cp.accessible}">
<section class="card" id="comments">
    <h2>Commentaires (${fn:length(page.comments)})</h2>
    <c:forEach var="cm" items="${cp.comments}">
        <div class="comment">
            <strong>${fn:escapeXml(cm.author.username)}</strong> <span class="muted small">${fmtx.date(cm.createdAt)}</span>
            <p class="pre">${fn:escapeXml(cm.text)}</p>
            <c:if test="${me.id == cm.author.id or me.id == ct.creator.id or me.role == 'ADMIN'}">
                <form method="post" action="${ctx}/content/comment/delete" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="commentId" value="${cm.id}">
                    <button class="link-btn" type="submit">Supprimer</button>
                </form>
            </c:if>
        </div>
    </c:forEach>
    <c:choose>
        <c:when test="${not empty me}">
            <form method="post" action="${ctx}/content/comment" class="form">
                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                <input type="hidden" name="id" value="${ct.id}">
                <textarea name="text" rows="3" maxlength="1000" required placeholder="Votre commentaire..."></textarea>
                <button class="btn" type="submit">Publier</button>
            </form>
        </c:when>
        <c:otherwise><p class="muted"><a href="${ctx}/login?next=/watch?id=${ct.id}">Connectez-vous</a> pour commenter.</p></c:otherwise>
    </c:choose>
</section>
</c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
