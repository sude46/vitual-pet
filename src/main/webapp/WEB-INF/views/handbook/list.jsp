<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>我的图鉴</h1>
        <div class="sub">系统会记录你领养过的种类、用过的道具和宠物经历过的状态</div>
    </div>
</div>

<div class="grid cols-3">
    <div class="card">
        <h3>已领养种类</h3>
        <c:choose>
            <c:when test="${empty handbook.SPECIES}"><div class="empty">暂无</div></c:when>
            <c:otherwise>
                <div class="grid cols-2">
                    <c:forEach items="${handbook.SPECIES}" var="h">
                        <div style="text-align:center;">
                            <div class="pet-thumb" style="aspect-ratio:1/1;">
                                <c:if test="${not empty h.imagePath}">
                                    <img src="${ctx}/${h.imagePath}" alt="${fn:escapeXml(h.displayName)}">
                                </c:if>
                            </div>
                            <div class="mt-16"><c:out value="${h.displayName}"/></div>
                            <div class="muted">${fn:replace(h.firstTime, 'T', ' ')}</div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h3>用过的道具</h3>
        <c:choose>
            <c:when test="${empty handbook.ITEM}"><div class="empty">暂无</div></c:when>
            <c:otherwise>
                <ul class="timeline">
                    <c:forEach items="${handbook.ITEM}" var="h">
                        <li>
                            <strong><c:out value="${h.displayName}"/></strong>
                            <div class="time">${fn:replace(h.firstTime, 'T', ' ')}</div>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h3>经历过的状态</h3>
        <c:choose>
            <c:when test="${empty handbook.STATUS}"><div class="empty">暂无</div></c:when>
            <c:otherwise>
                <ul class="timeline">
                    <c:forEach items="${handbook.STATUS}" var="h">
                        <li>
                            <strong><c:out value="${h.displayName}"/></strong>
                            <div class="time">${fn:replace(h.firstTime, 'T', ' ')}</div>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
