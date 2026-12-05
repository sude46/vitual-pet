<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="accCount" value="${pet.accessoryCount}"/>
<div class="page-head">
    <div>
        <h1><c:out value="${pet.nickname}"/> <span class="status-pill ${pet.statusCss}">${pet.statusText}</span> <span class="level-badge">Lv.${pet.level} · ${pet.levelTitle}</span></h1>
        <div class="sub">
            <c:out value="${pet.speciesName}"/> · 陪伴 ${pet.companionDays} 天 · 亲密度 ${pet.intimacy}
            · 上次互动：${empty pet.lastInteractTime ? '暂无' : fn:replace(pet.lastInteractTime, 'T', ' ')}
        </div>
    </div>
    <div class="flex">
        <form method="post" action="${ctx}/pet/${pet.id}/public" class="inline-form">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <button class="btn btn-small" type="submit">
                ${pet.isPublic == 1 ? '取消公开' : '公开宠物资料'}
            </button>
        </form>
        <a class="btn btn-small" href="${ctx}/export/pet?petId=${pet.id}">导出记录</a>
        <a class="btn btn-small btn-ghost" href="${ctx}/pet/list">返回我的宠物</a>
    </div>
</div>

<div class="grid cols-2">
    <div class="card">
        <div class="scene-frame">
            <div class="pet-scene pet-scene-detail" id="petScene"
                 data-mode="showcase"
                 data-model="${fn:escapeXml(pet.speciesModelKey)}"
                 data-status="${pet.status}"
                 data-level="${pet.level}"
                 data-theme="${fn:escapeXml(pet.roomTheme)}"
                 data-name="${fn:escapeXml(pet.nickname)}"
                 data-accessory="${fn:escapeXml(pet.accessory)}"
                 data-collar="${fn:escapeXml(pet.collarColor)}"
                 data-props="${fn:escapeXml(pet.roomProps)}"
                 data-react="${fn:escapeXml(react)}"
                 data-fallback="${ctx}/${fn:escapeXml(pet.speciesImage)}"></div>
        </div>
        <div class="scene-hint">点击小屋里的宠物，它会回应你</div>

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
        <div class="flex" style="align-items:center;justify-content:space-between;">
            <h3 style="margin:0;">和它互动</h3>
            <span class="hand-note" style="font-size:13px;">摸摸它，或喂点东西</span>
        </div>
        <div class="flex mt-8">
            <form method="post" action="${ctx}/pet/${pet.id}/feed" class="inline-form">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <button class="btn btn-primary" type="submit">喂食</button>
            </form>
            <form method="post" action="${ctx}/pet/${pet.id}/play" class="inline-form">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <button class="btn" type="submit">玩耍</button>
            </form>
        </div>
        <c:choose>
            <c:when test="${empty items}">
                <div class="muted mt-16" style="font-size:13px;">背包里暂时没有可用道具</div>
            </c:when>
            <c:otherwise>
                <details class="fold mt-16">
                    <summary>使用道具（${fn:length(items)} 种）</summary>
                    <div class="fold-body">
                        <form class="form" method="post" action="${ctx}/pet/${pet.id}/item">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <div class="form-row">
                                <div class="field">
                                    <label>选择道具</label>
                                    <select name="itemId" required>
                                        <c:forEach items="${items}" var="it">
                                            <option value="${it.itemId}">
                                                <c:out value="${it.itemName}"/>（剩 ${it.quantity}）
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="field" style="flex:none;justify-content:flex-end;">
                                    <label>&nbsp;</label>
                                    <button class="btn" type="submit">使用</button>
                                </div>
                            </div>
                        </form>
                    </div>
                </details>
            </c:otherwise>
        </c:choose>
    </div>

    <div>
        <div class="note tape tape-pink" style="margin-top:4px;">
            <div class="note-title">最近一条内心日记</div>
            <c:choose>
                <c:when test="${empty innerPage.list}">
                    <div class="note-body" style="font-size:15px;">它还没有写下心里话，等一次结算后再来看看。</div>
                </c:when>
                <c:otherwise>
                    <c:set var="latest" value="${innerPage.list[0]}"/>
                    <div class="note-body note-clamp"><c:out value="${latest.content}"/></div>
                    <div class="note-meta">
                        <span>${fn:replace(latest.createTime, 'T', ' ')}</span>
                        <span>只读 · ${latest.ruleTag}</span>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <details class="fold mt-24">
            <summary>小屋与装扮 <span class="tag tag-soft">已戴 ${accCount} 件</span></summary>
            <div class="fold-body">
                <div class="dress-sub">小屋主题</div>
                <div class="theme-picker">
                    <form method="post" action="${ctx}/pet/${pet.id}/room" class="inline-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="theme" value="cream">
                        <button type="submit" class="theme-option ${pet.roomTheme == 'cream' ? 'active' : ''}">
                            <span class="swatch swatch-cream"></span>奶油
                        </button>
                    </form>
                    <form method="post" action="${ctx}/pet/${pet.id}/room" class="inline-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="theme" value="forest">
                        <button type="submit" class="theme-option ${pet.roomTheme == 'forest' ? 'active' : ''}">
                            <span class="swatch swatch-forest"></span>森林
                        </button>
                    </form>
                    <form method="post" action="${ctx}/pet/${pet.id}/room" class="inline-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="theme" value="night">
                        <button type="submit" class="theme-option ${pet.roomTheme == 'night' ? 'active' : ''}">
                            <span class="swatch swatch-night"></span>星空
                        </button>
                    </form>
                </div>

                <div class="dress-sub mt-16">给它打扮 <span class="muted" style="font-weight:400;">最多 4 件</span></div>
                <form method="post" action="${ctx}/pet/${pet.id}/dress" class="dress-form">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <div class="chip-list dress-accessories">
                        <label class="chip"><input type="checkbox" name="accessory" value="bow" ${pet.hasAccessory('bow') ? 'checked' : ''}><span>蝴蝶结</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="beret" ${pet.hasAccessory('beret') ? 'checked' : ''}><span>贝雷帽</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="straw" ${pet.hasAccessory('straw') ? 'checked' : ''}><span>小草帽</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="wreath" ${pet.hasAccessory('wreath') ? 'checked' : ''}><span>花环</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="star" ${pet.hasAccessory('star') ? 'checked' : ''}><span>星星发夹</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="party" ${pet.hasAccessory('party') ? 'checked' : ''}><span>派对帽</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="halo" ${pet.hasAccessory('halo') ? 'checked' : ''}><span>光环</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="earmuffs" ${pet.hasAccessory('earmuffs') ? 'checked' : ''}><span>耳罩</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="flower" ${pet.hasAccessory('flower') ? 'checked' : ''}><span>耳边小花</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="glasses" ${pet.hasAccessory('glasses') ? 'checked' : ''}><span>圆框眼镜</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="sunglasses" ${pet.hasAccessory('sunglasses') ? 'checked' : ''}><span>墨镜</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="bell" ${pet.hasAccessory('bell') ? 'checked' : ''}><span>铃铛</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="scarf" ${pet.hasAccessory('scarf') ? 'checked' : ''}><span>围巾</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="bowtie" ${pet.hasAccessory('bowtie') ? 'checked' : ''}><span>领结</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="medal" ${pet.hasAccessory('medal') ? 'checked' : ''}><span>奖牌</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="cape" ${pet.hasAccessory('cape') ? 'checked' : ''}><span>披风</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="wings" ${pet.hasAccessory('wings') ? 'checked' : ''}><span>小翅膀</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="backpack" ${pet.hasAccessory('backpack') ? 'checked' : ''}><span>小书包</span></label>
                        <label class="chip"><input type="checkbox" name="accessory" value="bib" ${pet.hasAccessory('bib') ? 'checked' : ''}><span>围兜</span></label>
                    </div>
                    <div class="muted" style="font-size:12px;">已选 <span id="dressCount">${accCount}</span> / 4 件</div>

                    <div class="dress-row mt-8">
                        <span class="dress-label">项圈</span>
                        <div class="color-list">
                            <label class="color-chip" title="蜜桃"><input type="radio" name="collar" value="peach" ${pet.collarColor == 'peach' ? 'checked' : ''}><span class="dot dot-peach"></span></label>
                            <label class="color-chip" title="薄荷"><input type="radio" name="collar" value="mint" ${pet.collarColor == 'mint' ? 'checked' : ''}><span class="dot dot-mint"></span></label>
                            <label class="color-chip" title="天蓝"><input type="radio" name="collar" value="sky" ${pet.collarColor == 'sky' ? 'checked' : ''}><span class="dot dot-sky"></span></label>
                            <label class="color-chip" title="奶油"><input type="radio" name="collar" value="butter" ${pet.collarColor == 'butter' ? 'checked' : ''}><span class="dot dot-butter"></span></label>
                            <label class="color-chip" title="薰衣草"><input type="radio" name="collar" value="lavender" ${pet.collarColor == 'lavender' ? 'checked' : ''}><span class="dot dot-lavender"></span></label>
                            <label class="color-chip" title="莓红"><input type="radio" name="collar" value="red" ${pet.collarColor == 'red' ? 'checked' : ''}><span class="dot dot-red"></span></label>
                        </div>
                    </div>
                    <div class="dress-row">
                        <span class="dress-label">摆件</span>
                        <div class="chip-list">
                            <label class="chip"><input type="checkbox" name="props" value="ball" ${fn:contains(pet.roomProps, 'ball') ? 'checked' : ''}><span>小球</span></label>
                            <label class="chip"><input type="checkbox" name="props" value="yarn" ${fn:contains(pet.roomProps, 'yarn') ? 'checked' : ''}><span>毛线球</span></label>
                            <label class="chip"><input type="checkbox" name="props" value="frame" ${fn:contains(pet.roomProps, 'frame') ? 'checked' : ''}><span>相框</span></label>
                            <label class="chip"><input type="checkbox" name="props" value="garland" ${fn:contains(pet.roomProps, 'garland') ? 'checked' : ''}><span>彩旗</span></label>
                        </div>
                    </div>
                    <button class="btn btn-primary btn-small" type="submit">保存装扮</button>
                </form>
            </div>
        </details>

        <div class="card card-flat mt-16" style="padding:14px 16px;">
            <div class="muted" style="font-size:12.5px;margin:0;">
                内心日记由系统按属性与最近互动自动生成，任何用户都不能手写或修改正文。
            </div>
        </div>
    </div>
</div>

<div class="tabs" id="diary">
    <a class="${tab == 'care' ? 'active' : ''}" href="${ctx}/pet/${pet.id}?tab=care">培养日记</a>
    <a class="${tab == 'inner' ? 'active' : ''}" href="${ctx}/pet/${pet.id}?tab=inner">内心日记</a>
    <a class="${tab == 'journals' ? 'active' : ''}" href="${ctx}/pet/${pet.id}?tab=journals">主人心得</a>
</div>

<c:choose>
    <c:when test="${tab == 'inner'}">
        <div class="card tab-panel">
            <div class="flex justify-between">
                <h3>宠物内心日记</h3>
                <span class="muted">共 ${innerPage.total} 条</span>
            </div>
            <c:choose>
                <c:when test="${empty innerPage.list}">
                    <div class="empty">暂无内心日记</div>
                </c:when>
                <c:otherwise>
                    <div class="note-wall mt-16">
                        <c:forEach items="${innerPage.list}" var="d">
                            <div class="note">
                                <div class="note-body"><c:out value="${d.content}"/></div>
                                <div class="note-meta">
                                    <span>${fn:replace(d.createTime, 'T', ' ')}</span>
                                    <span>${d.ruleTag}</span>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                    <div class="pager">
                        <c:if test="${innerPage.hasPrev}">
                            <a href="${ctx}/pet/${pet.id}?tab=inner&page=${innerPage.page - 1}">上一页</a>
                        </c:if>
                        <span>第 ${innerPage.page} / ${innerPage.totalPages} 页</span>
                        <c:if test="${innerPage.hasNext}">
                            <a href="${ctx}/pet/${pet.id}?tab=inner&page=${innerPage.page + 1}">下一页</a>
                        </c:if>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </c:when>

    <c:when test="${tab == 'journals'}">
        <div class="card tab-panel">
            <div class="flex justify-between">
                <h3>主人心得</h3>
                <a class="btn btn-small btn-primary" href="${ctx}/journal/new?petId=${pet.id}">写一篇</a>
            </div>
            <c:choose>
                <c:when test="${empty journals}">
                    <div class="empty">还没有为它写过心得</div>
                </c:when>
                <c:otherwise>
                    <div class="note-wall mt-16">
                        <c:forEach items="${journals}" var="j">
                            <article class="note">
                                <div class="note-title"><c:out value="${j.title}"/></div>
                                <div class="note-body"><c:out value="${j.content}"/></div>
                                <div class="note-meta">
                                    <span>${fn:replace(j.updateTime, 'T', ' ')} · ${j.auditText}</span>
                                    <a class="btn btn-small" href="${ctx}/journal/edit/${j.id}">编辑</a>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </c:when>

    <c:otherwise>
        <div class="card tab-panel">
            <div class="flex justify-between">
                <h3>培养日记</h3>
                <form class="inline-form" method="get" action="${ctx}/pet/${pet.id}">
                    <input type="hidden" name="tab" value="care">
                    <input type="date" name="date" value="${date}">
                    <button class="btn btn-small" type="submit">按日期查看</button>
                    <c:if test="${not empty date}">
                        <a class="btn btn-small btn-ghost" href="${ctx}/pet/${pet.id}?tab=care">清除</a>
                    </c:if>
                </form>
            </div>

            <c:choose>
                <c:when test="${not empty date}">
                    <div class="muted mt-16">${date} 共 ${fn:length(dateDiaries)} 条记录</div>
                    <c:set var="careList" value="${dateDiaries}"/>
                    <c:set var="paged" value="false"/>
                </c:when>
                <c:otherwise>
                    <div class="muted mt-16">共 ${carePage.total} 条记录，互动后自动生成</div>
                    <c:set var="careList" value="${carePage.list}"/>
                    <c:set var="paged" value="true"/>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${empty careList}">
                    <div class="empty">暂无培养日记</div>
                </c:when>
                <c:otherwise>
                    <ul class="timeline mt-16">
                        <c:forEach items="${careList}" var="d">
                            <li>
                                <div class="flex justify-between">
                                    <span><span class="tag">${d.actionText}</span> <c:out value="${d.changeSummary}"/></span>
                                    <span class="time">${fn:replace(d.createTime, 'T', ' ')}</span>
                                </div>
                                <c:if test="${not empty d.remark}">
                                    <div class="muted" style="margin-top:4px;">备注：<c:out value="${d.remark}"/></div>
                                </c:if>
                                <form class="inline-form" method="post" action="${ctx}/pet/${pet.id}/remark" style="margin-top:8px;">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="diaryId" value="${d.id}">
                                    <input type="text" name="remark" value="${fn:escapeXml(d.remark)}"
                                           placeholder="补写一句备注" maxlength="100" style="width:240px;">
                                    <button class="btn btn-small" type="submit">保存备注</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                    <c:if test="${paged}">
                        <div class="pager">
                            <c:if test="${carePage.hasPrev}">
                                <a href="${ctx}/pet/${pet.id}?tab=care&page=${carePage.page - 1}">上一页</a>
                            </c:if>
                            <span>第 ${carePage.page} / ${carePage.totalPages} 页</span>
                            <c:if test="${carePage.hasNext}">
                                <a href="${ctx}/pet/${pet.id}?tab=care&page=${carePage.page + 1}">下一页</a>
                            </c:if>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </c:otherwise>
</c:choose>
<script src="${ctx}/static/js/three.min.js"></script>
<script src="${ctx}/static/js/pet-room.js"></script>
<script>
(function () {
    var form = document.querySelector('.dress-form');
    if (!form) { return; }
    var boxes = form.querySelectorAll('.dress-accessories input[type="checkbox"]');
    var counter = document.getElementById('dressCount');
    function refresh(source) {
        var checked = [];
        boxes.forEach(function (box) {
            if (box.checked) { checked.push(box); }
        });
        if (checked.length > 4) {
            if (source) { source.checked = false; }
            checked.pop();
        }
        boxes.forEach(function (box) {
            box.disabled = !box.checked && checked.length >= 4;
        });
        if (counter) { counter.textContent = checked.length; }
    }
    boxes.forEach(function (box) {
        box.addEventListener('change', function () { refresh(box); });
    });
    refresh(null);
})();
</script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
