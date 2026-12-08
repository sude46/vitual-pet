<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <h1>道具管理</h1>
</div>

<div class="card">
    <h2>新增道具</h2>
    <form class="form" method="post" action="${ctx}/admin/items/save?_csrf=${csrfToken}" enctype="multipart/form-data">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <div class="form-row">
            <div class="field">
                <label>名称</label>
                <input type="text" name="name" required maxlength="50">
            </div>
            <div class="field">
                <label>饥饿变化</label>
                <input type="number" name="hungerDelta" value="0" min="-100" max="100" required>
            </div>
            <div class="field">
                <label>心情变化</label>
                <input type="number" name="moodDelta" value="0" min="-100" max="100" required>
            </div>
            <div class="field">
                <label>健康变化</label>
                <input type="number" name="healthDelta" value="0" min="-100" max="100" required>
            </div>
            <div class="field">
                <label>售价（金币）</label>
                <input type="number" name="price" value="30" min="0" max="9999" required>
            </div>
        </div>
        <div class="field">
            <label>描述</label>
            <input type="text" name="description" maxlength="500">
        </div>
        <div class="field">
            <label>图片（jpg/png/gif，2MB 以内）</label>
            <input type="file" name="image" accept=".jpg,.jpeg,.png,.gif">
        </div>
        <button class="btn btn-primary" type="submit">保存道具</button>
    </form>
</div>

<div class="card mt-24">
    <h2>道具列表</h2>
    <table class="table">
        <thead>
        <tr><th>ID</th><th>图片</th><th>名称</th><th>属性变化</th><th>售价</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach items="${items}" var="it">
            <tr>
                <td>${it.id}</td>
                <td>
                    <c:if test="${not empty it.imagePath}">
                        <img src="${ctx}/${it.imagePath}" alt="" style="width:44px;height:44px;object-fit:contain;">
                    </c:if>
                </td>
                <td><c:out value="${it.name}"/><div class="muted"><c:out value="${it.description}"/></div></td>
                <td>饥饿 ${it.hungerDelta} / 心情 ${it.moodDelta} / 健康 ${it.healthDelta}</td>
                <td>${empty it.price ? 30 : it.price} 金币</td>
                <td>${it.onShelf == 1 ? '上架' : '下架'}</td>
                <td class="actions">
                    <form method="post" action="${ctx}/admin/items/${it.id}/toggle" class="inline-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <button class="btn btn-small" type="submit">${it.onShelf == 1 ? '下架' : '上架'}</button>
                    </form>
                    <form method="post" action="${ctx}/admin/items/${it.id}/delete" class="inline-form"
                          onsubmit="return confirm('删除道具会同时清理用户背包中的该道具，确定吗？');">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <button class="btn btn-small btn-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
            <tr>
                <td colspan="7" style="background:#fbfcff;">
                    <details>
                        <summary class="muted" style="cursor:pointer;">编辑「<c:out value="${it.name}"/>」</summary>
                        <form class="form mt-16" method="post"
                              action="${ctx}/admin/items/save?_csrf=${csrfToken}" enctype="multipart/form-data">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <input type="hidden" name="id" value="${it.id}">
                            <div class="form-row">
                                <div class="field">
                                    <label>名称</label>
                                    <input type="text" name="name" value="${fn:escapeXml(it.name)}" required maxlength="50">
                                </div>
                                <div class="field">
                                    <label>饥饿变化</label>
                                    <input type="number" name="hungerDelta" value="${it.hungerDelta}" min="-100" max="100" required>
                                </div>
                                <div class="field">
                                    <label>心情变化</label>
                                    <input type="number" name="moodDelta" value="${it.moodDelta}" min="-100" max="100" required>
                                </div>
                                <div class="field">
                                    <label>健康变化</label>
                                    <input type="number" name="healthDelta" value="${it.healthDelta}" min="-100" max="100" required>
                                </div>
                                <div class="field">
                                    <label>售价（金币）</label>
                                    <input type="number" name="price" value="${empty it.price ? 30 : it.price}" min="0" max="9999" required>
                                </div>
                            </div>
                            <div class="field">
                                <label>描述</label>
                                <input type="text" name="description" value="${fn:escapeXml(it.description)}" maxlength="500">
                            </div>
                            <div class="field">
                                <label>替换图片（留空则不修改）</label>
                                <input type="file" name="image" accept=".jpg,.jpeg,.png,.gif">
                            </div>
                            <button class="btn btn-primary btn-small" type="submit">保存修改</button>
                        </form>
                    </details>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<%@ include file="/WEB-INF/views/admin/footer.jspf" %>
