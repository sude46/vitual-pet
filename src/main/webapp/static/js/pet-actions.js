/**
 * 宠物互动异步提交：喂食、玩耍、使用道具。
 * 表单本身仍然保留，脚本不可用时浏览器会按原方式提交，功能不受影响。
 */
(function () {
    var meta = document.querySelector('meta[name="_csrf"]');
    var token = meta ? meta.content : '';
    if (!token) {
        return;
    }

    var forms = document.querySelectorAll('form[data-pet-action]');
    for (var i = 0; i < forms.length; i++) {
        forms[i].addEventListener('submit', onSubmit);
    }

    function onSubmit(event) {
        var form = event.currentTarget;
        if (form.getAttribute('data-busy') === '1') {
            event.preventDefault();
            return;
        }
        if (!window.fetch || !window.FormData) {
            return; // 交给浏览器正常提交
        }
        event.preventDefault();
        triggerReaction(form.getAttribute('data-pet-action'));
        form.setAttribute('data-busy', '1');
        var button = form.querySelector('button[type="submit"]');
        if (button) {
            button.disabled = true;
        }

        fetch(apiUrl(form), {
            method: 'POST',
            headers: {'X-CSRF-Token': token},
            body: new FormData(form),
            credentials: 'same-origin'
        }).then(function (response) {
            return response.text().then(function (text) {
                var json = null;
                try {
                    json = JSON.parse(text);
                } catch (e) {
                    throw new Error('操作失败，请刷新页面后重试');
                }
                if (!response.ok || !json || json.code !== 0) {
                    throw new Error((json && json.message) || '操作失败');
                }
                return json.data;
            });
        }).then(function (data) {
            updatePet(data);
            showToast((data.actionText || '互动成功') + ' · ' + (data.changeSummary || ''));
            try {
                sessionStorage.removeItem('petdiary.scroll');
            } catch (e) {
            }
        }).catch(function (error) {
            showToast(error.message || '网络异常，请稍后重试');
        }).finally(function () {
            form.removeAttribute('data-busy');
            if (button) {
                button.disabled = false;
            }
        });
    }

    /** 表单提交到页面控制器 /pet/{id}/action，异步接口为 /api/pet/{id}/action */
    function apiUrl(form) {
        var action = form.getAttribute('action') || '';
        var matched = action.match(/^(.*\/)pet\/(\d+)\/(feed|play|item)$/);
        return matched ? matched[1] + 'api/pet/' + matched[2] + '/' + matched[3] : action;
    }

    function updatePet(data) {
        if (!data) {
            return;
        }
        setValue('hunger', data.hunger);
        setValue('mood', data.mood);
        setValue('health', data.health);

        var pill = document.getElementById('petStatusPill');
        if (pill) {
            pill.className = 'status-pill ' + (data.statusCss || '');
            pill.textContent = data.statusText || '';
        }
        var badge = document.getElementById('petLevelBadge');
        if (badge) {
            badge.textContent = 'Lv.' + data.level + ' · ' + (data.levelTitle || '');
        }
        var intimacy = document.getElementById('petIntimacy');
        if (intimacy) {
            intimacy.textContent = data.intimacy;
        }
        var scene = document.getElementById('petScene');
        if (scene) {
            scene.setAttribute('data-status', data.status || 'NORMAL');
            scene.setAttribute('data-level', data.level || '1');
        }
        prependCareDiary(data);
    }

    function setValue(key, value) {
        var text = document.getElementById(key + 'Value');
        if (text) {
            text.textContent = value;
        }
        var bar = document.getElementById(key + 'Bar');
        if (bar) {
            var fill = bar.querySelector('i');
            if (fill) {
                fill.style.width = Math.max(0, Math.min(100, value)) + '%';
            }
        }
    }

    function prependCareDiary(data) {
        var timeline = document.querySelector('#diary .timeline');
        if (data.changed === false || !timeline || !data.changeSummary) {
            return;
        }
        var item = document.createElement('li');
        var head = document.createElement('div');
        head.className = 'flex justify-between';

        var left = document.createElement('span');
        var tag = document.createElement('span');
        tag.className = 'tag';
        tag.textContent = data.actionText || '互动';
        left.appendChild(tag);
        left.appendChild(document.createTextNode(' ' + data.changeSummary));

        var time = document.createElement('span');
        time.className = 'time';
        time.textContent = data.createTime || '刚刚';

        head.appendChild(left);
        head.appendChild(time);
        item.appendChild(head);

        var first = timeline.firstElementChild;
        timeline.insertBefore(item, first);
    }

    function triggerReaction(type) {
        var scene = document.getElementById('petScene');
        if (scene && typeof scene._petReaction === 'function') {
            scene._petReaction(type === 'item' ? 'item' : type);
        }
    }

    function showToast(message) {
        if (!message) {
            return;
        }
        var toast = document.createElement('div');
        toast.textContent = message;
        toast.style.cssText = 'position:fixed;left:50%;bottom:28px;transform:translateX(-50%);' +
            'background:rgba(47,53,66,.92);color:#fff;padding:10px 18px;border-radius:20px;' +
            'font-size:14px;z-index:9999;box-shadow:0 6px 20px rgba(0,0,0,.18);max-width:80%;';
        document.body.appendChild(toast);
        setTimeout(function () {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 2200);
    }
})();
