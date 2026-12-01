<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1><c:out value="${pet.nickname}"/> <span class="status-pill ${pet.statusCss}">${pet.statusText}</span> <span class="level-badge">Lv.${pet.level} · ${pet.levelTitle}</span></h1>
        <div class="sub">
            <c:out value="${pet.speciesName}"/> · 主人 <c:out value="${pet.ownerName}"/>
            · 陪伴 ${pet.companionDays} 天 · 亲密度 ${pet.intimacy}
        </div>
    </div>
    <div class="flex">
        <a class="btn btn-small btn-ghost" href="${ctx}/square">返回广场</a>
        <c:if test="${not empty me && me.id == pet.ownerId}">
            <a class="btn btn-small" href="${ctx}/pet/${pet.id}">进入管理</a>
        </c:if>
    </div>
</div>

<div class="grid cols-2">
    <div class="card">
        <div class="scene-frame">
            <div class="pet-scene pet-scene-detail"
                 data-mode="showcase"
                 data-model="${fn:escapeXml(pet.speciesModelKey)}"
                 data-status="${pet.status}"
                 data-level="${pet.level}"
                 data-theme="${fn:escapeXml(pet.roomTheme)}"
                 data-name="${fn:escapeXml(pet.nickname)}"
                 data-accessory="${fn:escapeXml(pet.accessory)}"
                 data-collar="${fn:escapeXml(pet.collarColor)}"
                 data-props="${fn:escapeXml(pet.roomProps)}"
                 data-fallback="${ctx}/${fn:escapeXml(pet.speciesImage)}"></div>
        </div>
        <div class="scene-hint">这是 ${fn:escapeXml(pet.nickname)} 被公开的小屋</div>

        <div class="stats mt-16">
            <div class="stat-row">
                <span class="label">饥饿值</span>
                <div class="bar bar-hunger"><i style="width:${pet.hunger}%"></i></div>
                <span class="value">${pet.hunger}</span>
            </div>
            <div class="stat-row">
                <span class="label">心情值</span>
                <div class="bar bar-mood"><i style="width:${pet.mood}%"></i></div>
                <span class="value">${pet.mood}</span>
            </div>
            <div class="stat-row">
                <span class="label">健康值</span>
                <div class="bar bar-health"><i style="width:${pet.health}%"></i></div>
                <span class="value">${pet.health}</span>
            </div>
        </div>
        <div class="divider"></div>
        <div class="muted" style="font-size:13px;">
            公开页面只展示宠物状态与外观，互动和日记仍然只在主人自己的主页里。
        </div>
    </div>

    <div>
        <div class="note tape tape-pink" style="margin-top:4px;">
            <div class="note-title">关于它</div>
            <div class="note-body" style="font-size:16px;">
                我是 <c:out value="${pet.nickname}"/>，<c:out value="${pet.speciesName}"/>。<br>
                已经和主人一起生活了 ${pet.companionDays} 天，现在是 Lv.${pet.level} 的${pet.levelTitle}。<br>
                亲密度 ${pet.intimacy}，住在一间${pet.themeText}里。
            </div>
            <div class="note-meta">
                <span>领养于 ${fn:replace(pet.createTime, 'T', ' ')}</span>
                <span>${pet.statusText}</span>
            </div>
        </div>

        <div class="card card-flat mt-16">
            <h3>它的装扮</h3>
            <div class="flex">
                <span class="tag">${pet.accessoryText}</span>
                <span class="tag tag-soft">项圈 · ${pet.collarText}</span>
                <span class="tag tag-sage">${pet.themeText}</span>
            </div>
            <div class="muted mt-8" style="font-size:13px;">小屋摆件：${pet.roomPropsText}</div>
        </div>

        <div class="card card-flat mt-16">
            <h3>成长</h3>
            <div class="flex" style="justify-content:space-between;">
                <span class="level-badge">Lv.${pet.level} · ${pet.levelTitle}</span>
                <span class="muted" style="font-size:12.5px;">${pet.exp} / ${pet.expNeed} 经验</span>
            </div>
            <div class="xp-bar mt-8"><i style="width:${pet.expPercent}%"></i></div>
            <div class="mini-stats mt-16">
                <span>陪伴 ${pet.companionDays} 天</span>
                <span>亲密度 ${pet.intimacy}</span>
                <span>${pet.isPublic == 1 ? '已公开' : '未公开'}</span>
            </div>
        </div>
    </div>
</div>
<script src="${ctx}/static/js/three.min.js"></script>
<script src="${ctx}/static/js/pet-room.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
