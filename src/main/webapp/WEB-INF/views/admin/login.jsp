<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>管理员登录 · 宠物日记</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card">
        <h1>管理后台</h1>
        <p class="muted">使用管理员账号登录</p>
        <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
        <form class="form" method="post" action="${ctx}/admin/login">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <div class="field">
                <label for="username">管理员账号</label>
                <input id="username" type="text" name="username" value="${fn:escapeXml(username)}" required>
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input id="password" type="password" name="password" required>
            </div>
            <button class="btn btn-primary btn-block" type="submit">登录后台</button>
        </form>
        <div class="auth-switch"><a href="${ctx}/">返回前台</a></div>
    </div>
</div>
</body>
</html>
