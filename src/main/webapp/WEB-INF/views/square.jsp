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
        <div class="section-head"><h2>公开心得</h2><span class="hand-note">大家替毛孩子写下的手账</span></div>
        <c:choose>
            <c:when test="${empty page.list}">
                <div class="card empty">暂时没有公开心得</div>
            </c:when>
            <c:otherwise>
                <div class="note-wall">
                    <c:forEach items="${page.list}" var="j">
                        <article class="note">
                            <div class="note-title"><c:out value="${j.title}"/></div>
                            <div class="note-body"><c:out value="${j.content}"/></div>
                            <div class="note-meta">
                                <span><c:out value="${j.authorName}"/> · <c:out value="${j.petName}"/></span>
                                <span>${fn:replace(j.updateTime, 'T', ' ')}</span>
                            </div>
                            <c:choose>
                                <c:when test="${not empty me}">
                                    <details style="margin-top:8px;">
                                        <summary class="muted" style="cursor:pointer;font-size:12px;">举报</summary>
                                        <form class="inline-form mt-16" method="post" action="${ctx}/report/create">
                                            <input type="hidden" name="_csrf" value="${csrfToken}">
                                            <input type="hidden" name="targetType" value="JOURNAL">
                                            <input type="hidden" name="targetId" value="${j.id}">
                                            <input type="hidden" name="from" value="/square">
                                            <input type="text" name="reason" placeholder="填写举报理由" required style="width:180px;">
                                            <button class="btn btn-small btn-danger" type="submit">提交</button>
                                        </form>
                                    </details>
                                </c:when>
                                <c:otherwise><a class="muted" href="${ctx}/login" style="font-size:12px;">登录后可举报</a></c:otherwise>
                            </c:choose>
                        </article>
                    </c:forEach>
                </div>
                <div class="pager">
                    <c:if test="${page.hasPrev}"><a href="${ctx}/square?page=${page.page - 1}&amp;pp=${petPage.page}">上一页</a></c:if>
                    <span>第 ${page.page} / ${page.totalPages} 页</span>
                    <c:if test="${page.hasNext}"><a href="${ctx}/square?page=${page.page + 1}&amp;pp=${petPage.page}">下一页</a></c:if>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div>
        <div class="section-head"><h2>公开宠物</h2><span class="hand-note">被主人介绍到广场的小家伙</span></div>
        <div class="grid cols-2">
            <c:forEach items="${pets}" var="p">
                <div class="card pet-card">
                    <a class="pet-thumb" href="${ctx}/square/pet/${p.id}">
                        <c:if test="${not empty p.speciesImage}">
                            <img src="${ctx}/${p.speciesImage}" alt="${fn:escapeXml(p.speciesName)}">
                        </c:if>
                    </a>
                    <div class="pet-name"><a href="${ctx}/square/pet/${p.id}"><c:out value="${p.nickname}"/></a></div>
                    <div class="pet-meta"><c:out value="${p.speciesName}"/> · <c:out value="${p.ownerName}"/></div>
                    <div><span class="status-pill ${p.statusCss}">${p.statusText}</span></div>
                    <div class="mini-stats">
                        <span>${p.accessoryText}</span>
                        <span>${p.themeText}</span>
                        <span>${p.collarText}项圈</span>
                    </div>
                    <a class="btn btn-small" href="${ctx}/square/pet/${p.id}">看看它的小屋</a>
                    <c:if test="${not empty me}">
                        <details>
                            <summary class="muted" style="cursor:pointer;font-size:12px;">举报该宠物</summary>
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
        <c:if test="${not empty pets}">
            <div class="pager">
                <c:if test="${petPage.hasPrev}"><a href="${ctx}/square?page=${page.page}&amp;pp=${petPage.page - 1}">上一页</a></c:if>
                <span>第 ${petPage.page} / ${petPage.totalPages} 页</span>
                <c:if test="${petPage.hasNext}"><a href="${ctx}/square?page=${page.page}&amp;pp=${petPage.page + 1}">下一页</a></c:if>
            </div>
        </c:if>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
