<%@ include file="/WEB-INF/views/common/header.jspf" %>
<section class="hero">
    <div class="hero-inner">
        <div class="hero-copy">
            <h1>陪一只电子宠物，慢慢长大</h1>
            <p>领养你的宠物，喂食、玩耍、使用道具，它会随时间变化状态；系统自动记录培养过程，并按它的心情写下只读的内心日记。你也可以写下主人心得，审核通过后分享到广场。</p>
            <div class="flex">
                <c:choose>
                    <c:when test="${not empty me}">
                        <a class="btn btn-primary" href="${ctx}/pet/list">进入我的宠物</a>
                        <a class="btn" href="${ctx}/species">去领养一只</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary" href="${ctx}/register">立即注册</a>
                        <a class="btn" href="${ctx}/login">已有账号，登录</a>
                    </c:otherwise>
                </c:choose>
                <a class="btn btn-ghost" href="${ctx}/square">逛逛公开广场</a>
            </div>
        </div>
        <div class="hero-scene">
            <c:set var="heroFallback" value="${ctx}/static/img/species-cat.svg"/>
            <c:if test="${not empty heroPet}">
                <c:set var="heroFallback" value="${ctx}/${heroPet.speciesImage}"/>
            </c:if>
            <div class="pet-scene pet-scene-hero"
                 data-model="${empty heroPet ? 'cat' : fn:escapeXml(heroPet.speciesModelKey)}"
                 data-status="${empty heroPet ? 'NORMAL' : heroPet.status}"
                 data-mode="showcase"
                 data-fallback="${heroFallback}"></div>
            <div class="scene-caption">
                <c:choose>
                    <c:when test="${not empty heroPet}">
                        <c:out value="${heroPet.nickname}"/> · <c:out value="${heroPet.speciesName}"/>
                    </c:when>
                    <c:otherwise>3D 宠物小屋</c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</section>

<div class="grid cols-2">
    <div>
        <div class="page-head"><h2>最新公开心得</h2><a href="${ctx}/square">查看全部</a></div>
        <c:choose>
            <c:when test="${empty journals}">
                <div class="card empty">还没有审核通过的心得，去广场看看吧</div>
            </c:when>
            <c:otherwise>
                <div class="grid">
                    <c:forEach items="${journals}" var="j">
                        <article class="card">
                            <div class="flex justify-between">
                                <h3><c:out value="${j.title}"/></h3>
                                <span class="muted"><c:out value="${j.authorName}"/> · <c:out value="${j.petName}"/></span>
                            </div>
                            <p class="muted" style="margin:6px 0 0;">
                                <c:out value="${fn:length(j.content) > 90 ? fn:substring(j.content, 0, 90).concat('…') : j.content}"/>
                            </p>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    <div>
        <div class="page-head"><h2>公开宠物</h2><a href="${ctx}/square">查看全部</a></div>
        <div class="grid cols-2">
            <c:forEach items="${pets}" var="p" end="3">
                <div class="card pet-card">
                    <div class="pet-thumb">
                        <c:if test="${not empty p.speciesImage}">
                            <img src="${ctx}/${p.speciesImage}" alt="${fn:escapeXml(p.speciesName)}">
                        </c:if>
                    </div>
                    <div class="pet-name"><c:out value="${p.nickname}"/></div>
                    <div class="muted"><c:out value="${p.speciesName}"/> · <c:out value="${p.ownerName}"/></div>
                    <div><span class="status-pill ${p.statusCss}">${p.statusText}</span></div>
                </div>
            </c:forEach>
            <c:if test="${empty pets}">
                <div class="card empty">暂无公开宠物</div>
            </c:if>
        </div>
    </div>
</div>
<script src="${ctx}/static/js/three.min.js"></script>
<script src="${ctx}/static/js/pet-room.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
