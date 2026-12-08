<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>金币商店</h1>
        <div class="sub">互动宠物、每日签到都能获得金币，金币可以在这里兑换道具</div>
    </div>
    <div class="flex" style="align-items:center; gap:10px;">
        <span class="tag">金币余额：<strong>${coins}</strong></span>
        <c:choose>
            <c:when test="${checkedIn}">
                <button class="btn btn-small" type="button" disabled>今日已签到</button>
            </c:when>
            <c:otherwise>
                <form method="post" action="${ctx}/shop/checkin" class="inline-form">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <button class="btn btn-primary btn-small" type="submit">每日签到 +10</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<c:choose>
    <c:when test="${empty items}">
        <div class="card empty">商店暂时没有上架的道具，稍后再来看看吧</div>
    </c:when>
    <c:otherwise>
        <div class="grid cols-3">
            <c:forEach items="${items}" var="it">
                <c:set var="price" value="${empty it.price or it.price lt 1 ? 30 : it.price}"/>
                <div class="card" style="text-align:center;">
                    <div class="pet-thumb" style="aspect-ratio:1/1;">
                        <c:if test="${not empty it.imagePath}">
                            <img src="${ctx}/${it.imagePath}" alt="${fn:escapeXml(it.name)}">
                        </c:if>
                    </div>
                    <div class="pet-name mt-16"><c:out value="${it.name}"/></div>
                    <div class="muted" style="min-height:38px;"><c:out value="${it.description}"/></div>
                    <div class="mini-stats">
                        <span>饥饿 ${it.hungerDelta >= 0 ? '+' : ''}${it.hungerDelta}</span>
                        <span>心情 ${it.moodDelta >= 0 ? '+' : ''}${it.moodDelta}</span>
                        <span>健康 ${it.healthDelta >= 0 ? '+' : ''}${it.healthDelta}</span>
                    </div>
                    <div class="flex justify-between mt-16" style="align-items:center;">
                        <span class="tag tag-soft">${price} 金币</span>
                        <c:choose>
                            <c:when test="${coins lt price}">
                                <button class="btn btn-small" type="button" disabled>金币不足</button>
                            </c:when>
                            <c:otherwise>
                                <form method="post" action="${ctx}/shop/buy" class="inline-form">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="itemId" value="${it.id}">
                                    <button class="btn btn-primary btn-small" type="submit">购买</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<div class="card mt-24">
    <h2>金币流水</h2>
    <c:choose>
        <c:when test="${empty logs}">
            <div class="empty">还没有金币记录，去和宠物互动或签到吧</div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <thead>
                <tr><th>时间</th><th>来源</th><th>变动</th><th>余额</th></tr>
                </thead>
                <tbody>
                <c:forEach items="${logs}" var="log">
                    <tr>
                        <td>${fn:replace(log.createTime, 'T', ' ')}</td>
                        <td>
                            <c:choose>
                                <c:when test="${log.reason == 'CHECKIN'}">每日签到</c:when>
                                <c:when test="${log.reason == 'INTERACT'}">互动奖励</c:when>
                                <c:when test="${log.reason == 'PURCHASE'}">商店兑换</c:when>
                                <c:otherwise><c:out value="${log.reason}"/></c:otherwise>
                            </c:choose>
                        </td>
                        <td>${log.delta > 0 ? '+' : ''}${log.delta}</td>
                        <td>${log.balanceAfter}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
