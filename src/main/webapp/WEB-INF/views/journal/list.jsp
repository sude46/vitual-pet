<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>主人心得</h1>
        <div class="sub">公开的心得需要管理员审核通过后才会出现在广场</div>
    </div>
    <a class="btn btn-primary" href="${ctx}/journal/new">写新心得</a>
</div>

<c:choose>
    <c:when test="${empty page.list}">
        <div class="card empty">还没有写过心得，<a href="${ctx}/journal/new">现在写一篇</a></div>
    </c:when>
    <c:otherwise>
        <div class="grid cols-2">
            <c:forEach items="${page.list}" var="j">
                <article class="card">
                    <div class="flex justify-between">
                        <h3><c:out value="${j.title}"/></h3>
                        <span class="tag">${j.auditText}</span>
                    </div>
                    <div class="muted"><c:out value="${j.petName}"/> · ${fn:replace(j.updateTime, 'T', ' ')}</div>
                    <p style="white-space:pre-wrap;max-height:150px;overflow:hidden;"><c:out value="${j.content}"/></p>
                    <c:if test="${j.auditStatus == 'REJECTED' and not empty j.rejectReason}">
                        <div class="alert alert-error" style="margin:8px 0;">驳回原因：<c:out value="${j.rejectReason}"/></div>
                    </c:if>
                    <div class="flex">
                        <a class="btn btn-small" href="${ctx}/journal/edit/${j.id}">编辑</a>
                        <form method="post" action="${ctx}/journal/delete/${j.id}" class="inline-form"
                              onsubmit="return confirm('确定删除这篇心得吗？');">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <button class="btn btn-small btn-danger" type="submit">删除</button>
                        </form>
                    </div>
                </article>
            </c:forEach>
        </div>
        <div class="pager">
            <c:if test="${page.hasPrev}"><a href="${ctx}/journal/list?page=${page.page - 1}">上一页</a></c:if>
            <span>第 ${page.page} / ${page.totalPages} 页</span>
            <c:if test="${page.hasNext}"><a href="${ctx}/journal/list?page=${page.page + 1}">下一页</a></c:if>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
