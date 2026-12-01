<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>服务器开小差了</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card" style="text-align:center;">
        <h1>500</h1>
        <p class="muted">服务器处理请求时出了点问题，请稍后重试。</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/">回到首页</a>
    </div>
</div>
</body>
</html>
