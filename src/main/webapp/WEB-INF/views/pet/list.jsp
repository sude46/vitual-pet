<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>我的宠物</h1>
        <div class="sub">当前 ${fn:length(pets)} / ${maxPets} 只，还可以领养 ${maxPets - fn:length(pets)} 只</div>
    </div>
    <a class="btn btn-primary" href="${ctx}/species">领养新宠物</a>
</div>

<c:choose>
    <c:when test="${empty pets}">
        <div class="card empty">
            你还没有宠物，<a href="${ctx}/species">去领养一只</a>吧
        </div>
    </c:when>
    <c:otherwise>
        <div class="grid cols-3">
            <c:forEach items="${pets}" var="p">
                <div class="card pet-card">
                    <a class="pet-thumb" href="${ctx}/pet/${p.id}">
                        <c:if test="${not empty p.speciesImage}">
                            <img src="${ctx}/${p.speciesImage}" alt="${fn:escapeXml(p.speciesName)}">
                        </c:if>
                    </a>
                    <div class="pet-name"><a href="${ctx}/pet/${p.id}"><c:out value="${p.nickname}"/></a></div>
                    <div class="flex" style="justify-content:center;">
                        <span class="level-badge">Lv.${p.level} · ${p.levelTitle}</span>
                        <span class="tag tag-soft">亲密度 ${p.intimacy}</span>
                    </div>
                    <div class="mini-stats"><span><c:out value="${p.speciesName}"/></span><span>陪伴 ${p.companionDays} 天</span></div>
                    <div class="stats">
                        <div class="stat-row">
                            <span class="label">饥饿</span>
                            <div class="bar bar-hunger"><i style="width:${p.hunger}%"></i></div>
                            <span class="value">${p.hunger}</span>
                        </div>
                        <div class="stat-row">
                            <span class="label">心情</span>
                            <div class="bar bar-mood"><i style="width:${p.mood}%"></i></div>
                            <span class="value">${p.mood}</span>
                        </div>
                        <div class="stat-row">
                            <span class="label">健康</span>
                            <div class="bar bar-health"><i style="width:${p.health}%"></i></div>
                            <span class="value">${p.health}</span>
                        </div>
                    </div>
                    <div class="flex justify-between">
                        <span class="status-pill ${p.statusCss}">${p.statusText}</span>
                        <a class="btn btn-small" href="${ctx}/pet/${p.id}">进入主页</a>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
