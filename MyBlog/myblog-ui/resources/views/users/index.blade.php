@extends('layouts.app')

@section('title', 'Users')

@section('content')
<div class="d-flex justify-content-between align-items-center mb-3">
    <h1>Users</h1>
    <a href="{{ route('users.create') }}" class="btn btn-primary">+ Add user</a>
</div>

<form method="GET" action="{{ route('users.index') }}" class="row g-2 align-items-end mb-3">
    <div class="col-md-5">
        <label class="form-label" for="q">Search</label>
        <input type="text" class="form-control" id="q" name="q" value="{{ request('q') }}" placeholder="Search by name or email">
    </div>
    <div class="col-md-3">
        <label class="form-label" for="status_id">Status</label>
        <select class="form-select" id="status_id" name="status_id">
            <option value="">All statuses</option>
            @foreach ($statuses as $status)
                <option value="{{ $status['id'] }}" @selected(request('status_id') == $status['id'])>{{ $status['name'] }}</option>
            @endforeach
        </select>
    </div>
    <div class="col-md-4">
        <button type="submit" class="btn btn-primary">Filter</button>
        <a href="{{ route('users.index') }}" class="btn btn-outline-secondary">Reset</a>
    </div>
</form>

<div class="card"><div class="table-responsive">
<table class="table table-hover mb-0 align-middle">
  <thead><tr><th>Name</th><th>Email</th><th>Status</th><th>Blogs</th><th class="text-end">Actions</th></tr></thead>
  <tbody>
  @forelse ($result['items'] as $user)
    <tr>
      <td class="fw-semibold">{{ $user['name'] }}</td>
      <td>{{ $user['email'] }}</td>
      <td><span class="badge {{ $user['status_name'] === 'Active' ? 'text-bg-success' : 'text-bg-secondary' }}">{{ $user['status_name'] ?? 'No status' }}</span></td>
      <td><span class="badge text-bg-light">{{ $user['blog_count'] }} {{ $user['blog_count'] == 1 ? 'post' : 'posts' }}</span></td>
      <td class="text-end">
        <a class="btn btn-sm btn-outline-primary" href="{{ route('users.edit', $user['id']) }}">Edit</a>
        <button type="button" class="btn btn-sm btn-outline-danger" data-delete-url="{{ route('users.destroy', $user['id']) }}"
                data-delete-type="user" data-delete-mode="soft" data-delete-name="{{ $user['name'] }}">Delete</button>
      </td>
    </tr>
  @empty
    <tr><td colspan="5" class="text-center text-muted py-4">No users found</td></tr>
  @endforelse
  </tbody>
</table>
</div></div>
@include('partials.pager', ['page' => $result, 'baseUrl' => route('users.index'), 'query' => request()->only('q', 'status_id')])
@endsection
