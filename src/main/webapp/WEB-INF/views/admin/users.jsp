<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <h1>用户管理</h1>
</div>

<c:choose>
    <c:when test="${empty page.list}">
        <div class="card empty">暂无用户</div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr><th>ID</th><th>用户名</th><th>昵称</th><th>角色</th><th>状态</th><th>注册时间</th><th>操作</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="u">
                <tr>
                    <td>${u.id}</td>
                    <td><c:out value="${u.username}"/></td>
                    <td><c:out value="${u.nickname}"/></td>
                    <td>${u.role == 'ADMIN' ? '管理员' : '普通用户'}</td>
                    <td>
                        <c:choose>
                            <c:when test="${u.status == 1}"><span class="status-pill normal">正常</span></c:when>
                            <c:otherwise><span class="status-pill weak">已禁用</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>${fn:replace(u.createTime, 'T', ' ')}</td>
                    <td class="actions">
                        <c:if test="${u.role != 'ADMIN'}">
                            <form method="post" action="${ctx}/admin/users/${u.id}/toggle" class="inline-form">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <button class="btn btn-small" type="submit">${u.status == 1 ? '禁用' : '解禁'}</button>
                            </form>
                            <form method="post" action="${ctx}/admin/users/${u.id}/delete" class="inline-form"
                                  onsubmit="return confirm('删除用户会同时删除其宠物和日记，确定吗？');">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <button class="btn btn-small btn-danger" type="submit">删除</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <div class="pager">
            <c:if test="${page.hasPrev}"><a href="${ctx}/admin/users?page=${page.page - 1}">上一页</a></c:if>
            <span>第 ${page.page} / ${page.totalPages} 页</span>
            <c:if test="${page.hasNext}"><a href="${ctx}/admin/users?page=${page.page + 1}">下一页</a></c:if>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
