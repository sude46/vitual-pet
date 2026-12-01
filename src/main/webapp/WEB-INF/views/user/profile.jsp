<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>个人中心</h1>
        <div class="sub">${user.username} · ${user.role == 'ADMIN' ? '管理员' : '普通用户'} · 注册于 ${fn:replace(user.createTime, 'T', ' ')}</div>
    </div>
</div>

<div class="grid cols-2">
    <div class="card">
        <h3>修改昵称</h3>
        <form class="form" method="post" action="${ctx}/user/profile">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <div class="field">
                <label for="nickname">昵称</label>
                <input id="nickname" type="text" name="nickname" maxlength="20" required
                       value="${fn:escapeXml(user.nickname)}">
            </div>
            <button class="btn btn-primary" type="submit">保存昵称</button>
        </form>
    </div>

    <div class="card">
        <h3>修改密码</h3>
        <form class="form" method="post" action="${ctx}/user/password">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <div class="field">
                <label for="oldPassword">原密码</label>
                <input id="oldPassword" type="password" name="oldPassword" required>
            </div>
            <div class="field">
                <label for="newPassword">新密码</label>
                <input id="newPassword" type="password" name="newPassword" required minlength="6" placeholder="至少 6 位">
            </div>
            <button class="btn btn-primary" type="submit">修改密码</button>
        </form>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
