<%@ include file="/WEB-INF/views/common/header.jspf" %>
<section class="hero">
    <div class="hero-inner">
        <div class="hero-copy">
            <div class="hand-note">一页一页，记录它长大的样子</div>
            <h1>陪一只电子宠物，<em>慢慢长大</em></h1>
            <p>领养你的宠物，喂食、玩耍、使用道具，它会随时间变化状态；系统自动记录培养过程，并按它的心情写下只读的内心日记。你也可以写下主人心得，审核通过后分享到广场。</p>
            <div class="hero-actions">
                <c:choose>
                    <c:when test="${not empty me}">
                        <a class="btn btn-primary btn-lg" href="${ctx}/pet/list">进入我的宠物</a>
                        <a class="btn btn-lg" href="${ctx}/species">去领养一只</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary btn-lg" href="${ctx}/register">立即注册</a>
                        <a class="btn btn-lg" href="${ctx}/login">已有账号，登录</a>
                    </c:otherwise>
                </c:choose>
                <a class="btn btn-ghost btn-lg" href="${ctx}/square">逛逛公开广场</a>
            </div>
            <div class="mini-stats mt-16">
                <span>9 种宠物</span>
                <span>3 类日记</span>
                <span>每 5 分钟自动成长</span>
            </div>
        </div>
        <div class="hero-scene">
            <div class="scene-frame">
                <c:set var="heroFallback" value="${ctx}/static/img/species-cat.svg"/>
                <c:if test="${not empty heroPet}">
                    <c:set var="heroFallback" value="${ctx}/${heroPet.speciesImage}"/>
                </c:if>
                <div class="pet-scene pet-scene-hero"
                     data-model="${empty heroPet ? 'cat' : fn:escapeXml(heroPet.speciesModelKey)}"
                     data-status="${empty heroPet ? 'NORMAL' : heroPet.status}"
                     data-level="${empty heroPet ? 1 : heroPet.level}"
                     data-theme="${empty heroPet ? 'cream' : fn:escapeXml(heroPet.roomTheme)}"
                     data-name="${empty heroPet ? '' : fn:escapeXml(heroPet.nickname)}"
                     data-accessory="${empty heroPet ? 'none' : fn:escapeXml(heroPet.accessory)}"
                     data-collar="${empty heroPet ? 'peach' : fn:escapeXml(heroPet.collarColor)}"
                     data-props="${empty heroPet ? '' : fn:escapeXml(heroPet.roomProps)}"
                     data-mode="showcase"
                     data-fallback="${heroFallback}"></div>
            </div>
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

<div class="steps">
    <div class="step">
        <span class="num">01</span>
        <h3>领养一只小家伙</h3>
        <p>猫、狗、兔、狐、企鹅等 9 种，每只都有自己的小脾气。</p>
    </div>
    <div class="step">
        <span class="num">02</span>
        <h3>照顾它的日常</h3>
        <p>喂食、陪玩、用道具，饥饿、心情和健康会随时间变化。</p>
    </div>
    <div class="step">
        <span class="num">03</span>
        <h3>写下你们的手账</h3>
        <p>培养日记自动生成，内心日记由它自己写，心得可以分享到广场。</p>
    </div>
</div>

<div class="grid cols-2">
    <div>
        <div class="section-head">
            <h2>最新公开心得</h2>
            <a class="more" href="${ctx}/square">全部手账 →</a>
        </div>
        <c:choose>
            <c:when test="${empty journals}">
                <div class="card empty">还没有审核通过的心得，去广场看看吧</div>
            </c:when>
            <c:otherwise>
                <div class="note-wall">
                    <c:forEach items="${journals}" var="j">
                        <a class="note" href="${ctx}/square">
                            <span class="note-pin">·</span>
                            <div class="note-title"><c:out value="${j.title}"/></div>
                            <div class="note-body"><c:out value="${fn:length(j.content) > 110 ? fn:substring(j.content, 0, 110).concat('…') : j.content}"/></div>
                            <div class="note-meta">
                                <span><c:out value="${j.authorName}"/> · <c:out value="${j.petName}"/></span>
                                <span>已审核</span>
                            </div>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    <div>
        <div class="section-head">
            <h2>公开宠物</h2>
            <a class="more" href="${ctx}/square">去广场看看 →</a>
        </div>
        <div class="grid cols-2">
            <c:forEach items="${pets}" var="p" end="3">
                <div class="card pet-card">
                    <a class="pet-thumb" href="${ctx}/square/pet/${p.id}">
                        <c:if test="${not empty p.speciesImage}">
                            <img src="${ctx}/${p.speciesImage}" alt="${fn:escapeXml(p.speciesName)}">
                        </c:if>
                    </a>
                    <div class="pet-name"><a href="${ctx}/square/pet/${p.id}"><c:out value="${p.nickname}"/></a></div>
                    <div class="pet-meta"><c:out value="${p.speciesName}"/> · <c:out value="${p.ownerName}"/></div>
                    <div><span class="status-pill ${p.statusCss}">${p.statusText}</span></div>
                    <div class="mini-stats"><span>${p.accessoryText}</span><span>${p.themeText}</span></div>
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
