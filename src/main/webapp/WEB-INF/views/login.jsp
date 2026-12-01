<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 · 宠物日记</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card">
        <h1>欢迎回来</h1>
        <p class="muted">登录后继续照顾你的宠物</p>
        <c:if test="${not empty message}"><div class="alert alert-success"><c:out value="${message}"/></div></c:if>
        <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
        <form class="form" method="post" action="${ctx}/login">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <input type="hidden" name="redirect" value="${fn:escapeXml(redirect)}">
            <div class="field">
                <label for="username">用户名</label>
                <input id="username" type="text" name="username" value="${fn:escapeXml(username)}" required autocomplete="username">
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input id="password" type="password" name="password" required autocomplete="current-password">
            </div>
            <button class="btn btn-primary btn-block" type="submit">登录</button>
        </form>
        <div class="auth-switch">还没有账号？<a href="${ctx}/register">立即注册</a> · <a href="${ctx}/">返回首页</a></div>
    </div>
</div>
</body>
</html>
