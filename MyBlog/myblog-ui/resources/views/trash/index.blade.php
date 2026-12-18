@extends('layouts.app')

@section('title', 'Trash')

@section('content')
<h1 class="h3 mb-1">Trash</h1>
<p class="text-muted">Soft-deleted items can be restored. Permanent deletes cannot be undone.</p>

<div class="row g-4">
  <div class="col-lg-6">
    <div class="card h-100">
      <div class="card-header fw-semibold">Deleted users</div>
      <div class="card-body p-0">
        <table class="table table-hover mb-0 align-middle">
          <thead><tr><th>Name</th><th>Deleted</th><th class="text-end">Actions</th></tr></thead>
          <tbody>
          @forelse ($users as $u)
            <tr>
              <td class="fw-semibold">{{ $u['name'] }}</td>
              <td class="text-muted small">{{ \App\Support\TimeAgo::from($u['deleted_at'] ?? null) }}</td>
              <td class="text-end">
                <form method="POST" action="{{ route('trash.users.restore', $u['id']) }}" class="d-inline">
                  @csrf
                  <button type="submit" class="btn btn-sm btn-outline-primary">Restore</button>
                </form>
                <button type="button" class="btn btn-sm btn-outline-danger"
                        data-delete-url="{{ route('trash.users.destroy', $u['id']) }}"
                        data-delete-type="user" data-delete-mode="permanent"
                        data-delete-name="{{ $u['name'] }}">Delete forever</button>
              </td>
            </tr>
          @empty
            <tr><td colspan="4" class="text-center text-muted py-4">Trash is empty for users</td></tr>
          @endforelse
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <div class="col-lg-6">
    <div class="card h-100">
      <div class="card-header fw-semibold">Deleted blogs</div>
      <div class="card-body p-0">
        <table class="table table-hover mb-0 align-middle">
          <thead><tr><th>Title</th><th>Author</th><th>Deleted</th><th class="text-end">Actions</th></tr></thead>
          <tbody>
          @forelse ($blogs as $b)
            <tr>
              <td class="fw-semibold">{{ $b['title'] }}</td>
              <td>{{ $b['author_name'] ?? '' }}</td>
              <td class="text-muted small">{{ \App\Support\TimeAgo::from($b['deleted_at'] ?? null) }}</td>
              <td class="text-end">
                <form method="POST" action="{{ route('trash.blogs.restore', $b['id']) }}" class="d-inline">
                  @csrf
                  <button type="submit" class="btn btn-sm btn-outline-primary">Restore</button>
                </form>
                <button type="button" class="btn btn-sm btn-outline-danger"
                        data-delete-url="{{ route('trash.blogs.destroy', $b['id']) }}"
                        data-delete-type="blog" data-delete-mode="permanent"
                        data-delete-name="{{ $b['title'] }}">Delete forever</button>
              </td>
            </tr>
          @empty
            <tr><td colspan="4" class="text-center text-muted py-4">Trash is empty for blogs</td></tr>
          @endforelse
          </tbody>
        </table>
      </div>
    </div>
  </div>
</div>

@include('partials.delete_modal')
@endsection
