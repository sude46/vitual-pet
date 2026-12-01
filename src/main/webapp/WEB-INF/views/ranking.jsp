<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>亲密度排行榜</h1>
        <div class="sub">公开宠物里，和主人最黏糊的小家伙们</div>
    </div>
    <div class="flex">
        <a class="btn btn-small" href="${ctx}/ranking">刷新排名</a>
        <c:if test="${not empty me}">
            <a class="btn btn-small btn-ghost" href="${ctx}/achievements">我的成长手账</a>
        </c:if>
    </div>
</div>

<c:if test="${not empty privatePets}">
    <div class="card card-flat" style="padding:12px 16px;margin-bottom:18px;">
        <span class="tag tag-soft">上榜提示</span>
        <span class="muted" style="font-size:13px;">
            排行榜只统计已公开的宠物，你还有 ${fn:length(privatePets)} 只未公开：
            <c:forEach items="${privatePets}" var="pp" varStatus="st"><a href="${ctx}/pet/${pp.id}"><c:out value="${pp.nickname}"/></a><c:if test="${not st.last}">、</c:if></c:forEach>
            。在详情页点「公开宠物资料」后，刷新本页即可参与排名。
        </span>
    </div>
</c:if>

<c:choose>
    <c:when test="${empty top}">
        <div class="card empty">还没有公开宠物，去广场看看吧</div>
    </c:when>
    <c:otherwise>
        <div class="podium">
            <c:forEach items="${top}" var="p" begin="0" end="2" varStatus="s">
                <div class="card rank-card">
                    <div class="rank-no">NO.${s.index + 1}</div>
                    <div class="rank-thumb">
                        <c:if test="${not empty p.speciesImage}">
                            <img src="${ctx}/${p.speciesImage}" alt="${fn:escapeXml(p.speciesName)}">
                        </c:if>
                    </div>
                    <div class="pet-name"><c:out value="${p.nickname}"/></div>
                    <div class="pet-meta"><c:out value="${p.speciesName}"/> · <c:out value="${p.ownerName}"/></div>
                    <div class="flex" style="justify-content:center;margin-top:8px;">
                        <span class="level-badge">Lv.${p.level}</span>
                        <span class="tag tag-soft">亲密度 ${p.intimacy}</span>
                    </div>
                    <div class="muted" style="font-size:12px;margin-top:6px;">陪伴 ${p.companionDays} 天</div>
                </div>
            </c:forEach>
        </div>

        <c:if test="${fn:length(top) > 3}">
            <div class="section-head mt-24"><h2>继续加油</h2></div>
            <div class="rank-list">
                <c:forEach items="${top}" var="p" begin="3" varStatus="s">
                    <div class="rank-row">
                        <span class="no">${s.count + 3}</span>
                        <div>
                            <div class="name"><c:out value="${p.nickname}"/> <span class="level-badge">Lv.${p.level}</span></div>
                            <div class="meta"><c:out value="${p.speciesName}"/> · <c:out value="${p.ownerName}"/> · 陪伴 ${p.companionDays} 天</div>
                        </div>
                        <div class="score">${p.intimacy}</div>
                    </div>
                </c:forEach>
            </div>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
