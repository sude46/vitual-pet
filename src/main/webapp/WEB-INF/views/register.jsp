<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 · 宠物日记</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card">
        <h1>创建账号</h1>
        <p class="muted">注册后会赠送基础道具，方便马上开始养成</p>
        <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
        <form class="form" method="post" action="${ctx}/register">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <div class="field">
                <label for="username">用户名</label>
                <input id="username" type="text" name="username" value="${fn:escapeXml(username)}"
                       required placeholder="3-20 位字母、数字或下划线" autocomplete="username">
            </div>
            <div class="field">
                <label for="nickname">昵称（可选）</label>
                <input id="nickname" type="text" name="nickname" value="${fn:escapeXml(nickname)}" placeholder="别人看到的名字">
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input id="password" type="password" name="password" required placeholder="至少 6 位" autocomplete="new-password">
            </div>
            <button class="btn btn-primary btn-block" type="submit">注册并登录</button>
        </form>
        <div class="auth-switch">已有账号？<a href="${ctx}/login">去登录</a> · <a href="${ctx}/">返回首页</a></div>
    </div>
</div>
</body>
</html>
