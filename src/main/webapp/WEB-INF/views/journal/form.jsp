<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="page-head">
    <div>
        <h1>${empty journal ? '写新心得' : '编辑心得'}</h1>
        <div class="sub">心得与培养日记分开保存，公开后需审核</div>
    </div>
    <a class="btn" href="${ctx}/journal/list">返回列表</a>
</div>

<div class="card">
    <form class="form" method="post" action="${ctx}/journal/${empty journal ? 'create' : 'update'}">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <c:if test="${not empty journal}">
            <input type="hidden" name="id" value="${journal.id}">
            <input type="hidden" name="petId" value="${journal.petId}">
            <div class="field">
                <label>关联宠物</label>
                <input type="text" value="${fn:escapeXml(journal.petName)}" disabled>
            </div>
        </c:if>
        <c:if test="${empty journal}">
            <div class="field">
                <label>关联宠物</label>
                <select name="petId" required>
                    <c:forEach items="${pets}" var="p">
                        <option value="${p.id}" ${petId == p.id ? 'selected' : ''}>
                            <c:out value="${p.nickname}"/>（<c:out value="${p.speciesName}"/>）
                        </option>
                    </c:forEach>
                </select>
            </div>
        </c:if>
        <div class="field">
            <label for="title">标题</label>
            <input id="title" type="text" name="title" maxlength="100" required
                   value="${fn:escapeXml(journal.title)}" placeholder="例如：星星来到我家的第一周">
        </div>
        <div class="field">
            <label for="content">正文</label>
            <textarea id="content" name="content" required maxlength="5000"
                      placeholder="写下这段时间的观察和心情"><c:out value="${journal.content}"/></textarea>
        </div>
        <div class="field">
            <label>
                <input type="checkbox" name="isPublic" value="1"
                       ${journal.isPublic == 1 ? 'checked' : ''} style="width:auto;">
                公开到广场（需管理员审核）
            </label>
        </div>
        <div class="flex">
            <button class="btn btn-primary" type="submit">${empty journal ? '保存' : '更新'}</button>
            <a class="btn btn-ghost" href="${ctx}/journal/list">取消</a>
        </div>
    </form>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
