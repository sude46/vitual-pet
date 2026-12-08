(function () {
    'use strict';

    // 表单提交前确认：<form data-confirm="...">
    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form || form.tagName !== 'FORM') { return; }
        var message = form.getAttribute('data-confirm');
        if (message && !window.confirm(message)) {
            e.preventDefault();
            e.stopPropagation();
        }
    }, true);

    // 返回上一页：<a data-back>
    document.addEventListener('click', function (e) {
        var link = e.target && e.target.closest ? e.target.closest('[data-back]') : null;
        if (!link) { return; }
        e.preventDefault();
        window.history.back();
    });

    // 记住滚动位置：表单提交、日记页签/分页跳转时使用
    var KEY = 'petdiary.scroll';
    if ('scrollRestoration' in history) {
        history.scrollRestoration = 'manual';
    }
    function saveScroll() {
        try {
            sessionStorage.setItem(KEY, JSON.stringify({
                path: location.pathname,
                y: window.pageYOffset || document.documentElement.scrollTop || 0,
                time: Date.now()
            }));
        } catch (err) { }
    }
    function scrollToY(y) {
        var tries = 0;
        (function tick() {
            window.scrollTo(0, y);
            tries++;
            if (Math.abs(window.pageYOffset - y) > 3 && tries < 16) {
                setTimeout(tick, 120);
            }
        })();
    }
    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form || form.tagName !== 'FORM') { return; }
        if (form.target && form.target !== '_self') { return; }
        saveScroll();
    }, true);
    document.addEventListener('click', function (e) {
        var link = e.target && e.target.closest ? e.target.closest('#diary a') : null;
        if (!link || link.target === '_blank') { return; }
        saveScroll();
    }, true);
    function restore() {
        try {
            var raw = sessionStorage.getItem(KEY);
            if (!raw) { return; }
            sessionStorage.removeItem(KEY);
            var saved = JSON.parse(raw);
            if (saved.path !== location.pathname) { return; }
            if (Date.now() - saved.time > 15000) { return; }
            scrollToY(saved.y);
        } catch (err) { }
    }
    if (document.readyState === 'complete') {
        restore();
    } else {
        window.addEventListener('load', restore);
    }
})();
