<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <h1>举报处理</h1>
</div>

<div class="tabs">
    <a class="${status == 'PENDING' ? 'active' : ''}" href="${ctx}/admin/reports?status=PENDING">未处理</a>
    <a class="${status == 'HANDLED' ? 'active' : ''}" href="${ctx}/admin/reports?status=HANDLED">已处理</a>
    <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/reports?status=">全部</a>
</div>

<c:choose>
    <c:when test="${empty page.list}">
        <div class="card empty">没有举报记录</div>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr><th>ID</th><th>举报人</th><th>对象</th><th>理由</th><th>时间</th><th>状态</th><th>处理</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${page.list}" var="r">
                <tr>
                    <td>${r.id}</td>
                    <td><c:out value="${r.reporterName}"/></td>
                    <td>
                        ${r.targetType == 'JOURNAL' ? '心得' : '宠物'} #${r.targetId}
                        <div class="muted"><c:out value="${r.targetTitle}"/></div>
                    </td>
                    <td><c:out value="${r.reason}"/></td>
                    <td>${fn:replace(r.createTime, 'T', ' ')}</td>
                    <td>
                        <c:choose>
                            <c:when test="${r.status == 'PENDING'}"><span class="status-pill hungry">未处理</span></c:when>
                            <c:otherwise><span class="status-pill normal">已处理</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${r.status == 'PENDING'}">
                                <form class="inline-form" method="post" action="${ctx}/admin/reports/${r.id}/handle">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="status" value="${status}">
                                    <input type="text" name="note" placeholder="处理备注" style="width:150px;">
                                    <button class="btn btn-small btn-primary" type="submit">标记已处理</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <span class="muted"><c:out value="${r.adminNote}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <div class="pager">
            <c:if test="${page.hasPrev}">
                <a href="${ctx}/admin/reports?status=${status}&page=${page.page - 1}">上一页</a>
            </c:if>
            <span>第 ${page.page} / ${page.totalPages} 页</span>
            <c:if test="${page.hasNext}">
                <a href="${ctx}/admin/reports?status=${status}&page=${page.page + 1}">下一页</a>
            </c:if>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
