{{-- One reusable delete confirmation dialog, driven by public/js/app.js.
     Triggers carry data-delete-url / data-delete-type / data-delete-mode / data-delete-name. --}}
<div class="modal fade" id="deleteModal" tabindex="-1" aria-labelledby="deleteModalTitle" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title" id="deleteModalTitle">Delete item?</h5>        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cancel"></button>
      </div>
      <div class="modal-body">
        <p class="mb-0" id="deleteModalMessage"></p>
      </div>
      <div class="modal-footer">
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
        <button type="button" class="btn btn-danger" id="deleteModalConfirm">Delete</button>
      </div>
    </div>
  </div>
</div>

{{-- Hidden form the confirm button submits (works for every DELETE route). --}}
<form id="delete-form" method="POST" action="">
    @csrf
    @method('DELETE')
</form>
