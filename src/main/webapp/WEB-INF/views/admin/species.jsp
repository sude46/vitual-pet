<%@ include file="/WEB-INF/views/admin/common.jspf" %>
<div class="admin-head">
    <h1>宠物种类</h1>
</div>

<div class="card">
    <h2>新增种类</h2>
    <form class="form" method="post" action="${ctx}/admin/species/save?_csrf=${csrfToken}" enctype="multipart/form-data">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <div class="form-row">
            <div class="field">
                <label>名称</label>
                <input type="text" name="name" required maxlength="50">
            </div>
            <div class="field">
                <label>3D 模型</label>
                <select name="modelKey">
                    <option value="cat" selected>猫</option>
                    <option value="dog">狗</option>
                    <option value="rabbit">兔</option>
                    <option value="fox">狐</option>
                    <option value="penguin">企鹅</option>
                    <option value="hamster">仓鼠</option>
                    <option value="corgi">柯基</option>
                    <option value="panda">熊猫</option>
                    <option value="chinchilla">龙猫</option>
                </select>
            </div>
            <div class="field">
                <label>初始饥饿</label>
                <input type="number" name="initHunger" value="80" min="0" max="100" required>
            </div>
            <div class="field">
                <label>初始心情</label>
                <input type="number" name="initMood" value="80" min="0" max="100" required>
            </div>
            <div class="field">
                <label>初始健康</label>
                <input type="number" name="initHealth" value="80" min="0" max="100" required>
            </div>
        </div>
        <div class="field">
            <label>介绍</label>
            <input type="text" name="description" maxlength="500">
        </div>
        <div class="field">
            <label>图片（jpg/png/gif，2MB 以内）</label>
            <input type="file" name="image" accept=".jpg,.jpeg,.png,.gif">
        </div>
        <button class="btn btn-primary" type="submit">保存种类</button>
    </form>
</div>

<div class="card mt-24">
    <h2>种类列表</h2>
    <table class="table">
        <thead>
        <tr><th>ID</th><th>图片</th><th>名称</th><th>初始属性</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach items="${speciesList}" var="s">
            <tr>
                <td>${s.id}</td>
                <td>
                    <c:if test="${not empty s.imagePath}">
                        <img src="${ctx}/${s.imagePath}" alt="" style="width:52px;height:40px;object-fit:contain;">
                    </c:if>
                </td>
                <td><c:out value="${s.name}"/><div class="muted"><c:out value="${s.description}"/></div></td>
                <td>${s.initHunger} / ${s.initMood} / ${s.initHealth}</td>
                <td>${s.enabled == 1 ? '启用' : '停用'}</td>
                <td class="actions">
                    <form method="post" action="${ctx}/admin/species/${s.id}/toggle" class="inline-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <button class="btn btn-small" type="submit">${s.enabled == 1 ? '停用' : '启用'}</button>
                    </form>
                    <form method="post" action="${ctx}/admin/species/${s.id}/delete" class="inline-form"
                          onsubmit="return confirm('确定删除该种类吗？');">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <button class="btn btn-small btn-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
            <tr>
                <td colspan="6" style="background:#fbfcff;">
                    <details>
                        <summary class="muted" style="cursor:pointer;">编辑「<c:out value="${s.name}"/>」</summary>
                        <form class="form mt-16" method="post"
                              action="${ctx}/admin/species/save?_csrf=${csrfToken}" enctype="multipart/form-data">
                            <input type="hidden" name="_csrf" value="${csrfToken}">
                            <input type="hidden" name="id" value="${s.id}">
                            <div class="form-row">
                                <div class="field">
                                    <label>名称</label>
                                    <input type="text" name="name" value="${fn:escapeXml(s.name)}" required maxlength="50">
                                </div>
                                <div class="field">
                                    <label>3D 模型</label>
                                    <select name="modelKey">
                                        <option value="cat" ${s.modelKey == 'cat' ? 'selected' : ''}>猫</option>
                                        <option value="dog" ${s.modelKey == 'dog' ? 'selected' : ''}>狗</option>
                                        <option value="rabbit" ${s.modelKey == 'rabbit' ? 'selected' : ''}>兔</option>
                                        <option value="fox" ${s.modelKey == 'fox' ? 'selected' : ''}>狐</option>
                                        <option value="penguin" ${s.modelKey == 'penguin' ? 'selected' : ''}>企鹅</option>
                                        <option value="hamster" ${s.modelKey == 'hamster' ? 'selected' : ''}>仓鼠</option>
                                        <option value="corgi" ${s.modelKey == 'corgi' ? 'selected' : ''}>柯基</option>
                                        <option value="panda" ${s.modelKey == 'panda' ? 'selected' : ''}>熊猫</option>
                                        <option value="chinchilla" ${s.modelKey == 'chinchilla' ? 'selected' : ''}>龙猫</option>
                                    </select>
                                </div>
                                <div class="field">
                                    <label>初始饥饿</label>
                                    <input type="number" name="initHunger" value="${s.initHunger}" min="0" max="100" required>
                                </div>
                                <div class="field">
                                    <label>初始心情</label>
                                    <input type="number" name="initMood" value="${s.initMood}" min="0" max="100" required>
                                </div>
                                <div class="field">
                                    <label>初始健康</label>
                                    <input type="number" name="initHealth" value="${s.initHealth}" min="0" max="100" required>
                                </div>
                            </div>
                            <div class="field">
                                <label>介绍</label>
                                <input type="text" name="description" value="${fn:escapeXml(s.description)}" maxlength="500">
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
