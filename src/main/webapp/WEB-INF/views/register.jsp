<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Inscription"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="card narrow">
    <h1>Creer un compte</h1>
    <c:if test="${not empty error}"><div class="alert alert-error">${fn:escapeXml(error)}</div></c:if>
    <form method="post" action="${ctx}/register" class="form">
        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
        <label>Je suis
            <select name="role">
                <option value="FAN" ${param.role != 'CREATOR' ? 'selected' : ''}>Fan : je veux suivre des createurs</option>
                <option value="CREATOR" ${param.role == 'CREATOR' ? 'selected' : ''}>Createur : je veux publier du contenu</option>
            </select>
        </label>
        <label>Nom d'utilisateur
            <input type="text" name="username" value="${fn:escapeXml(param.username)}" required minlength="3" maxlength="50">
        </label>
        <label>Email
            <input type="email" name="email" value="${fn:escapeXml(param.email)}" required>
        </label>
        <label>Mot de passe <small class="muted">(8 caracteres minimum, au moins une lettre et un chiffre)</small>
            <input type="password" name="password" required minlength="8">
        </label>
        <label>Confirmation
            <input type="password" name="confirm" required minlength="8">
        </label>
        <button class="btn" type="submit">Creer mon compte</button>
    </form>
</section>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
