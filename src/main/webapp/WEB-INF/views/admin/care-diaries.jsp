<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <h1>培养日记</h1>
    <span class="muted">共 ${page.total} 条</span>
</div>

<c:choose>
    <c:when test="${empty page.list}">
        <div class="card empty">暂无培养日记</div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr><th>ID</th><th>宠物</th><th>动作</th><th>属性变化</th><th>备注</th><th>时间</th><th>操作</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="d">
                <tr>
                    <td>${d.id}</td>
                    <td><c:out value="${d.petName}"/></td>
                    <td>${d.actionText}</td>
                    <td><c:out value="${d.changeSummary}"/></td>
                    <td><c:out value="${d.remark}"/></td>
                    <td>${fn:replace(d.createTime, 'T', ' ')}</td>
                    <td>
                        <form method="post" action="${ctx}/admin/care-diaries/${d.id}/delete" class="inline-form"
                              onsubmit="return confirm('确定删除这条记录吗？');">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <button class="btn btn-small btn-danger" type="submit">删除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <div class="pager">
            <c:if test="${page.hasPrev}"><a href="${ctx}/admin/care-diaries?page=${page.page - 1}">上一页</a></c:if>
            <span>第 ${page.page} / ${page.totalPages} 页</span>
            <c:if test="${page.hasNext}"><a href="${ctx}/admin/care-diaries?page=${page.page + 1}">下一页</a></c:if>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
