<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>公开广场</h1>
        <div class="sub">这里只展示审核通过的主人心得和主人主动公开的宠物</div>
    </div>
    <c:if test="${not empty me}">
        <a class="btn btn-primary" href="${ctx}/journal/new">写一篇心得</a>
    </c:if>
</div>

<div class="grid cols-2">
    <div>
        <h2>公开心得</h2>
        <c:choose>
            <c:when test="${empty page.list}">
                <div class="card empty">暂时没有公开心得</div>
            </c:when>
            <c:otherwise>
                <div class="grid">
                    <c:forEach items="${page.list}" var="j">
                        <article class="card">
                            <div class="flex justify-between">
                                <h3><c:out value="${j.title}"/></h3>
                                <span class="muted"><c:out value="${j.authorName}"/> · <c:out value="${j.petName}"/></span>
                            </div>
                            <p style="margin:8px 0;"><c:out value="${j.content}"/></p>
                            <div class="flex justify-between">
                                <span class="muted">${fn:replace(j.updateTime, 'T', ' ')}</span>
                                <c:choose>
                                    <c:when test="${not empty me}">
                                        <details>
                                            <summary class="muted" style="cursor:pointer;">举报</summary>
                                            <form class="inline-form mt-16" method="post" action="${ctx}/report/create">
                                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                                <input type="hidden" name="targetType" value="JOURNAL">
                                                <input type="hidden" name="targetId" value="${j.id}">
                                                <input type="hidden" name="from" value="/square">
                                                <input type="text" name="reason" placeholder="填写举报理由" required style="width:200px;">
                                                <button class="btn btn-small btn-danger" type="submit">提交</button>
                                            </form>
                                        </details>
                                    </c:when>
                                    <c:otherwise><a class="muted" href="${ctx}/login">登录后可举报</a></c:otherwise>
                                </c:choose>
                            </div>
                        </article>
                    </c:forEach>
                </div>
                <div class="pager">
                    <c:if test="${page.hasPrev}"><a href="${ctx}/square?page=${page.page - 1}">上一页</a></c:if>
                    <span>第 ${page.page} / ${page.totalPages} 页</span>
                    <c:if test="${page.hasNext}"><a href="${ctx}/square?page=${page.page + 1}">下一页</a></c:if>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div>
        <h2>公开宠物</h2>
        <div class="grid cols-2">
            <c:forEach items="${pets}" var="p">
                <div class="card pet-card">
                    <div class="pet-thumb">
                        <c:if test="${not empty p.speciesImage}">
                            <img src="${ctx}/${p.speciesImage}" alt="${fn:escapeXml(p.speciesName)}">
                        </c:if>
                    </div>
                    <div class="pet-name"><c:out value="${p.nickname}"/></div>
                    <div class="muted"><c:out value="${p.speciesName}"/> · <c:out value="${p.ownerName}"/></div>
                    <div><span class="status-pill ${p.statusCss}">${p.statusText}</span></div>
                    <c:if test="${not empty me}">
                        <details>
                            <summary class="muted" style="cursor:pointer;">举报该宠物</summary>
                            <form class="form mt-16" method="post" action="${ctx}/report/create">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="targetType" value="PET">
                                <input type="hidden" name="targetId" value="${p.id}">
                                <input type="hidden" name="from" value="/square">
                                <input type="text" name="reason" placeholder="填写举报理由" required>
                                <button class="btn btn-small btn-danger" type="submit">提交举报</button>
                            </form>
                        </details>
                    </c:if>
                </div>
            </c:forEach>
            <c:if test="${empty pets}">
                <div class="card empty">暂无公开宠物</div>
            </c:if>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
