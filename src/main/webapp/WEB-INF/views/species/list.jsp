<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>宠物种类</h1>
        <div class="sub">已领养 ${myPetCount} / ${maxPets} 只</div>
    </div>
    <a class="btn" href="${ctx}/pet/list">返回我的宠物</a>
</div>

<div class="grid cols-3">
    <c:forEach items="${speciesList}" var="s">
        <div class="card pet-card">
            <div class="pet-thumb">
                <c:if test="${not empty s.imagePath}">
                    <img src="${ctx}/${s.imagePath}" alt="${fn:escapeXml(s.name)}">
                </c:if>
            </div>
            <div class="pet-name"><c:out value="${s.name}"/></div>
            <p class="muted" style="min-height:48px;margin:0;"><c:out value="${s.description}"/></p>
            <div class="muted">初始属性 ${s.initHunger} / ${s.initMood} / ${s.initHealth}</div>
            <c:choose>
                <c:when test="${myPetCount >= maxPets}">
                    <div class="alert alert-info" style="margin:0;">已达领养上限，先照顾好现有的宠物吧</div>
                </c:when>
                <c:otherwise>
                    <form class="form" method="post" action="${ctx}/species/adopt">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="speciesId" value="${s.id}">
                        <input type="text" name="nickname" placeholder="给它起个名字（可留空）" maxlength="20">
                        <button class="btn btn-primary" type="submit">领养</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </c:forEach>
    <c:if test="${empty speciesList}">
        <div class="card empty">暂无可用种类</div>
    </c:if>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
