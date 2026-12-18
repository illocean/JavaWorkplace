@extends('layouts.app')

@section('title', $user ? 'Edit user' : 'Add user')

@section('content')
<div class="row justify-content-center">
  <div class="col-lg-6">
    <h1 class="h3 mb-1">{{ $user ? 'Edit user' : 'Add user' }}</h1>
    <p class="text-muted">{{ $user ? "Update this user's details and save your changes." : 'Add a new user to MyBlog.' }}</p>

    <div class="card"><div class="card-body">
      {{-- Errors are produced by the REST API and shown under each field. --}}
      <form method="POST" action="{{ $user ? route('users.update', $user['id']) : route('users.store') }}">
        @if ($user) @method('PUT') @endif
        @csrf

        <div class="mb-3">
          <label class="form-label" for="name">Name <span class="text-danger">*</span></label>
          <input type="text" class="form-control @error('name') is-invalid @enderror" id="name" name="name"
                 value="{{ old('name', $user['name'] ?? '') }}" maxlength="255" autocomplete="off">
          @error('name')<div class="invalid-feedback">{{ $message }}</div>@enderror
        </div>

        <div class="mb-3">
          <label class="form-label" for="email">Email <span class="text-danger">*</span></label>
          <input type="text" class="form-control @error('email') is-invalid @enderror" id="email" name="email"
                 value="{{ old('email', $user['email'] ?? '') }}" maxlength="255" autocomplete="off">
          @error('email')<div class="invalid-feedback">{{ $message }}</div>@enderror
        </div>

        <div class="mb-3">
          <label class="form-label" for="status_id">Status</label>
          <select class="form-select @error('status_id') is-invalid @enderror" id="status_id" name="status_id">
            <option value="">No status</option>
            @foreach ($statuses as $status)
              <option value="{{ $status['id'] }}" @selected(old('status_id', $user['status_id'] ?? '') == $status['id'])>{{ $status['name'] }}</option>
            @endforeach
          </select>
          @error('status_id')<div class="invalid-feedback">{{ $message }}</div>@enderror
        </div>

        <div class="d-flex gap-2">
          <button type="submit" class="btn btn-primary">{{ $user ? 'Save changes' : 'Save user' }}</button>
          <a href="{{ route('users.index') }}" class="btn btn-outline-secondary">Cancel</a>
        </div>
      </form>
    </div></div>
  </div>
</div>
@endsection
