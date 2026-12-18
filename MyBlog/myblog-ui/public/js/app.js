// Delete confirmation modal (Bootstrap) driven by [data-delete-trigger] buttons.
// Trigger attributes: data-delete-url, data-delete-name, data-flash (optional message
// shown after redirect), data-redirect (optional fallback target).
(function () {
  'use strict';

  var form = document.getElementById('delete-form');
  if (!form) return;

  document.addEventListener('click', function (e) {
    var trigger = e.target.closest('[data-delete-trigger]');
    if (!trigger) return;
    e.preventDefault();

    var name = trigger.getAttribute('data-delete-name') || 'this item';
    var message = document.getElementById('deleteModalMessage');
    if (message) message.textContent = 'Delete "' + name + '"? This cannot be undone.';

    var confirmBtn = document.getElementById('deleteModalConfirm');
    if (!confirmBtn) return;

    // Replace the button so stale handlers from a previous trigger are gone.
    var fresh = confirmBtn.cloneNode(true);
    confirmBtn.parentNode.replaceChild(fresh, confirmBtn);

    fresh.addEventListener('click', function () {
      form.setAttribute('action', trigger.getAttribute('data-delete-url'));
      var flash = trigger.getAttribute('data-flash');
      if (flash) {
        var input = document.createElement('input');
        input.type = 'hidden';
        input.name = 'flash';
        input.value = flash;
        form.appendChild(input);
      }
      form.submit();
    });

    var modal = bootstrap.Modal.getOrCreateInstance(document.getElementById('deleteModal'));
    modal.show();
  });
})();