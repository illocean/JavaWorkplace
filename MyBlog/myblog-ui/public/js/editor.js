// MyBlog UI: reusable delete modal + contenteditable rich text editor.
document.addEventListener('DOMContentLoaded', function () {
    // ---- Reusable delete confirmation modal -------------------------------
    var deleteForm = document.getElementById('delete-form');
    var deleteModalEl = document.getElementById('deleteModal');

    if (deleteForm && deleteModalEl) {
        var modal = new bootstrap.Modal(deleteModalEl);
        var msgEl = document.getElementById('deleteModalMessage');
        var confirmBtn = document.getElementById('deleteModalConfirm');
        var pendingUrl = null;

        document.addEventListener('click', function (e) {
            var trigger = e.target.closest('[data-delete-url]');
            if (!trigger) return;
            e.preventDefault();

            var name = trigger.dataset.deleteName || 'this item';
            var type = trigger.dataset.deleteType || 'item';
            var permanent = trigger.dataset.deleteMode === 'permanent';
            var typeLabel = type.charAt(0).toUpperCase() + type.slice(1);

            document.getElementById('deleteModalTitle').textContent = 'Delete ' + type + '?';
            confirmBtn.textContent = permanent ? 'Delete forever' : 'Delete';

            var message;
            if (permanent && type === 'user') {
                message = 'Permanently remove "' + name + '"? Their blogs and comments will also be removed, and this cannot be undone.';
            } else if (permanent) {
                message = 'Permanently remove "' + name + '"? This cannot be undone.';
            } else {
                message = 'Delete "' + name + '"? The ' + type + ' will move to Trash and can be restored later.';
            }
            msgEl.textContent = message;
            pendingUrl = trigger.dataset.deleteUrl;
            modal.show();
        });

        confirmBtn.addEventListener('click', function () {
            if (pendingUrl) {
                deleteForm.action = pendingUrl;
                deleteForm.submit();
            }
            modal.hide();
        });
    }

    // ---- Contenteditable blog body editor ---------------------------------
    var editor = document.getElementById('body-editor');
    var hidden = document.getElementById('body');
    var toolbar = document.getElementById('editor-toolbar');

    if (editor && hidden && toolbar) {
        // Keep the hidden textarea in sync on every input and on submit.
        function sync() {
            hidden.value = editor.innerHTML;
        }
        editor.addEventListener('input', sync);
        editor.closest('form').addEventListener('submit', sync);
        sync();

        // Paste as plain text only.
        editor.addEventListener('paste', function (e) {
            e.preventDefault();
            var text = (e.clipboardData || window.clipboardData).getData('text/plain');
            document.execCommand('insertText', false, text);
        });

        // Toolbar buttons.
        toolbar.addEventListener('click', function (e) {
            var btn = e.target.closest('button[data-cmd]');
            if (!btn) return;
            e.preventDefault();
            var cmd = btn.dataset.cmd;

            if (cmd === 'createLink') {
                var url = prompt('Link URL:');
                if (url) document.execCommand('createLink', false, url);
                return;
            }
            document.execCommand(cmd, false, btn.dataset.value || null);
            editor.focus();
        });

        // Placeholder when empty.
        function placeholder() {
            if (editor.textContent.trim() === '' && !editor.querySelector('img')) {
                editor.classList.add('text-muted');
            } else {
                editor.classList.remove('text-muted');
            }
        }
        editor.addEventListener('input', placeholder);
        editor.addEventListener('focus', function () {
            if (editor.classList.contains('text-muted')) {
                editor.textContent = '';
                editor.classList.remove('text-muted');
                editor.focus();
            }
        });
        editor.addEventListener('blur', placeholder);
        placeholder();
    }
});
