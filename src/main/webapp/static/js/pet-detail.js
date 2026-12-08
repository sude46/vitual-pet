(function () {
    'use strict';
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
