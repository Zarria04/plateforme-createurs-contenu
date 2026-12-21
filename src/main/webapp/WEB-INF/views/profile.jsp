<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Mon profil"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Mon profil</h1>
<div class="grid two">
    <section class="card">
        <h2>Informations</h2>
        <p class="muted">Nom d'utilisateur : <strong>${fn:escapeXml(profile.username)}</strong> · Role : ${profile.role}
            · Membre depuis le ${fmtx.date(profile.createdAt)}</p>
        <form method="post" action="${ctx}/profile" class="form">
            <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
            <label>Email <input type="email" name="email" value="${fn:escapeXml(profile.email)}" required></label>
            <label>Biographie <textarea name="bio" rows="4" maxlength="500">${fn:escapeXml(profile.bio)}</textarea></label>
            <button class="btn" type="submit">Enregistrer</button>
        </form>
    </section>
    <section class="card">
        <h2>Changer de mot de passe</h2>
        <form method="post" action="${ctx}/profile" class="form">
            <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
            <input type="hidden" name="action" value="password">
            <label>Mot de passe actuel <input type="password" name="current" required></label>
            <label>Nouveau mot de passe <input type="password" name="password" required minlength="8"></label>
            <label>Confirmation <input type="password" name="confirm" required minlength="8"></label>
            <button class="btn" type="submit">Modifier</button>
        </form>
    </section>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
