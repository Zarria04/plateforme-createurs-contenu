<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Connexion"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="card narrow">
    <h1>Connexion</h1>
    <c:if test="${not empty error}"><div class="alert alert-error">${fn:escapeXml(error)}</div></c:if>
    <form method="post" action="${ctx}/login" class="form">
        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
        <input type="hidden" name="next" value="${fn:escapeXml(next)}">
        <label>Nom d'utilisateur ou email
            <input type="text" name="login" value="${fn:escapeXml(login)}" required autofocus>
        </label>
        <label>Mot de passe
            <input type="password" name="password" required>
        </label>
        <button class="btn" type="submit">Se connecter</button>
    </form>
    <p class="muted">Pas encore de compte ? <a href="${ctx}/register">Inscrivez-vous</a></p>
</section>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
