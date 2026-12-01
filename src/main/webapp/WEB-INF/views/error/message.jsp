<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card" style="max-width:620px;margin:40px auto;text-align:center;">
    <h1 style="font-size:22px;">操作没有完成</h1>
    <p class="muted"><c:out value="${message}"/></p>
    <div class="flex" style="justify-content:center;margin-top:16px;">
        <a class="btn btn-primary" href="javascript:history.back()">返回上一页</a>
        <a class="btn" href="${ctx}/">回到首页</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
