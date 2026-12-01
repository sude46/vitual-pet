<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <div>
        <h1>数据总览</h1>
        <div class="muted">欢迎，<c:out value="${me.nickname}"/></div>
    </div>
    <form method="post" action="${ctx}/admin/settle" class="inline-form">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <button class="btn btn-primary" type="submit">立即结算一次全宠物状态</button>
    </form>
</div>

<div class="stat-cards">
    <div class="stat-card">
        <div class="num">${userCount}</div>
        <div class="cap">用户数</div>
    </div>
    <div class="stat-card">
        <div class="num">${petCount}</div>
        <div class="cap">宠物数</div>
    </div>
    <div class="stat-card">
        <div class="num">${pendingJournalCount}</div>
        <div class="cap">待审心得</div>
    </div>
    <div class="stat-card">
        <div class="num">${pendingReportCount}</div>
        <div class="cap">未处理举报</div>
    </div>
</div>

<div class="card mt-24">
    <div class="flex justify-between">
        <h2 style="margin:0;">待审核心得</h2>
        <a class="btn btn-small" href="${ctx}/admin/journals">去审核</a>
    </div>
    <c:choose>
        <c:when test="${empty recentJournals}">
            <div class="empty">暂无待审核内容</div>
        </c:when>
        <c:otherwise>
            <table class="table mt-16">
                <thead>
                <tr><th>标题</th><th>作者</th><th>宠物</th><th>提交时间</th><th>操作</th></tr>
                </thead>
                <tbody>
                <c:forEach items="${recentJournals}" var="j">
                    <tr>
                        <td><c:out value="${j.title}"/></td>
                        <td><c:out value="${j.authorName}"/></td>
                        <td><c:out value="${j.petName}"/></td>
                        <td>${fn:replace(j.createTime, 'T', ' ')}</td>
                        <td><a class="btn btn-small" href="${ctx}/admin/journals">审核</a></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<div class="alert alert-info mt-24">
    定时任务每 5 分钟自动结算一次；上面的按钮只用于答辩演示，不能替代定时逻辑。
</div>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
