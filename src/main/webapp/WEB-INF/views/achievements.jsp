<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>成长手账</h1>
        <div class="sub">每一次喂食、陪玩和写下的话，都会变成它长大的证据</div>
    </div>
    <a class="btn btn-small btn-ghost" href="${ctx}/ranking">看看亲密度排行 →</a>
</div>

<div class="overview">
    <div class="card">
        <div class="num">${stats.pets}</div>
        <div class="cap">领养的宠物</div>
    </div>
    <div class="card">
        <div class="num">Lv.${stats.maxLevel}</div>
        <div class="cap">最高等级</div>
    </div>
    <div class="card">
        <div class="num">${stats.maxIntimacy}</div>
        <div class="cap">最高亲密度</div>
    </div>
    <div class="card">
        <div class="num">${stats.unlocked} / ${stats.total}</div>
        <div class="cap">已解锁成就</div>
    </div>
</div>

<div class="section-head mt-24"><h2>成就墙</h2><span class="hand-note">慢慢来，都会点亮的</span></div>
<div class="grid cols-3">
    <c:forEach items="${achievements}" var="a">
        <div class="ach ${a.unlocked ? 'unlocked' : 'locked'}">
            <div class="ach-icon"><c:out value="${a.icon}"/></div>
            <div>
                <h3><c:out value="${a.name}"/></h3>
                <p><c:out value="${a.description}"/></p>
                <c:if test="${a.unlocked}">
                    <div class="ach-time">${fn:replace(a.unlockTime, 'T', ' ')} 解锁</div>
                </c:if>
            </div>
        </div>
    </c:forEach>
</div>

<div class="section-head mt-24"><h2>宠物成长</h2><span class="hand-note">经验来自每一次互动</span></div>
<c:choose>
    <c:when test="${empty pets}">
        <div class="card empty">还没有宠物，先去领养一只吧</div>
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
                    <div class="mini-stats"><span>陪伴 ${p.companionDays} 天</span></div>
                    <div>
                        <div class="xp-bar"><i style="width:${p.expPercent}%"></i></div>
                        <div class="muted" style="font-size:12px;margin-top:4px;">${p.exp} / ${p.expNeed} 经验</div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
