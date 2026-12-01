<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <h1>宠物管理</h1>
    <span class="muted">共 ${fn:length(pets)} 只宠物</span>
</div>

<c:choose>
    <c:when test="${empty pets}">
        <div class="card empty">暂无宠物</div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr><th>ID</th><th>昵称</th><th>种类</th><th>主人</th><th>属性</th><th>状态</th><th>公开</th><th>操作</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${pets}" var="p">
                <tr>
                    <td>${p.id}</td>
                    <td><c:out value="${p.nickname}"/></td>
                    <td><c:out value="${p.speciesName}"/></td>
                    <td><c:out value="${p.ownerName}"/></td>
                    <td>${p.hunger} / ${p.mood} / ${p.health}</td>
                    <td><span class="status-pill ${p.statusCss}">${p.statusText}</span></td>
                    <td>${p.isPublic == 1 ? '是' : '否'}</td>
                    <td class="actions">
                        <form method="post" action="${ctx}/admin/pets/${p.id}/delete" class="inline-form"
                              onsubmit="return confirm('删除宠物会同时删除其三类日记，确定吗？');">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <button class="btn btn-small btn-danger" type="submit">删除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
