<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="${empty user.id ? 'Nouvel utilisateur' : 'Modifier un utilisateur'}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="card narrow">
    <h1>${empty user.id ? 'Nouvel utilisateur' : 'Modifier un utilisateur'}</h1>
    <form method="post" action="${ctx}/admin/users/save" class="form">
        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
        <input type="hidden" name="id" value="${user.id}">
        <label>Nom d'utilisateur <input type="text" name="username" value="${fn:escapeXml(user.username)}" required minlength="3" maxlength="50"></label>
        <label>Email <input type="email" name="email" value="${fn:escapeXml(user.email)}" required></label>
        <label>Role
            <select name="role">
                <c:forEach var="r" items="${roles}"><option value="${r}" ${r == user.role ? 'selected' : ''}>${r}</option></c:forEach>
            </select>
        </label>
        <label>Biographie <textarea name="bio" rows="3" maxlength="500">${fn:escapeXml(user.bio)}</textarea></label>
        <label>${empty user.id ? 'Mot de passe' : 'Nouveau mot de passe (laisser vide pour ne pas changer)'}
            <input type="password" name="password" minlength="8" ${empty user.id ? 'required' : ''}>
        </label>
        <label class="check"><input type="checkbox" name="active" ${empty user.id or user.active ? 'checked' : ''}> Compte actif</label>
        <button class="btn" type="submit">Enregistrer</button>
        <a href="${ctx}/admin/users">Annuler</a>
    </form>
</section>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
