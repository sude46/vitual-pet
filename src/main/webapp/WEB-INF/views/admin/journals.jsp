<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <div>
        <h1>心得审核</h1>
        <div class="muted">公开心得审核通过后才会在广场显示</div>
    </div>
</div>

<div class="tabs">
    <a class="${status == 'PENDING' ? 'active' : ''}" href="${ctx}/admin/journals?status=PENDING">待审核</a>
    <a class="${status == 'APPROVED' ? 'active' : ''}" href="${ctx}/admin/journals?status=APPROVED">已通过</a>
    <a class="${status == 'REJECTED' ? 'active' : ''}" href="${ctx}/admin/journals?status=REJECTED">已驳回</a>
    <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/journals?status=">全部</a>
</div>

<c:choose>
    <c:when test="${empty page.list}">
        <div class="card empty">当前分类下没有心得</div>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <c:forEach items="${page.list}" var="j">
                <div class="card">
                    <div class="flex justify-between">
                        <h3><c:out value="${j.title}"/></h3>
                        <span class="tag">${j.auditText}</span>
                    </div>
                    <div class="muted">
                        <c:out value="${j.authorName}"/> · <c:out value="${j.petName}"/> ·
                        ${fn:replace(j.createTime, 'T', ' ')}
                    </div>
                    <p style="white-space:pre-wrap;"><c:out value="${j.content}"/></p>
                    <c:if test="${not empty j.rejectReason}">
                        <div class="alert alert-error" style="margin:8px 0;">驳回原因：<c:out value="${j.rejectReason}"/></div>
                    </c:if>
                    <div class="flex">
                        <c:if test="${j.auditStatus == 'PENDING'}">
                            <form method="post" action="${ctx}/admin/journals/${j.id}/audit" class="inline-form">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="status" value="${status}">
                                <input type="hidden" name="approve" value="true">
                                <button class="btn btn-small btn-primary" type="submit">审核通过</button>
                            </form>
                            <form method="post" action="${ctx}/admin/journals/${j.id}/audit" class="inline-form">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="status" value="${status}">
                                <input type="hidden" name="approve" value="false">
                                <input type="text" name="reason" placeholder="驳回原因" required style="width:180px;">
                                <button class="btn btn-small btn-danger" type="submit">驳回</button>
                            </form>
                        </c:if>
                        <form method="post" action="${ctx}/admin/journals/${j.id}/delete" class="inline-form"
                              onsubmit="return confirm('确定删除这条心得吗？');">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <input type="hidden" name="status" value="${status}">
                            <button class="btn btn-small btn-danger" type="submit">删除</button>
                        </form>
                    </div>
                </div>
            </c:forEach>
        </div>
        <div class="pager">
            <c:if test="${page.hasPrev}">
                <a href="${ctx}/admin/journals?status=${status}&page=${page.page - 1}">上一页</a>
            </c:if>
            <span>第 ${page.page} / ${page.totalPages} 页</span>
            <c:if test="${page.hasNext}">
                <a href="${ctx}/admin/journals?status=${status}&page=${page.page + 1}">下一页</a>
            </c:if>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
