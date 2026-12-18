@extends('layouts.app')

@section('title', $blog['title'])

@section('content')
<div class="mb-3">
  <a href="{{ route('blogs.index') }}" class="text-decoration-none">&larr; Back to blogs</a>
</div>

<div class="card mb-4">
  <div class="card-body">
    <div class="mb-2">
      @if ($blog['category_name'])
        <span class="badge text-bg-primary">{{ $blog['category_name'] }}</span>
      @endif
      @foreach ($blog['tags'] ?? [] as $tag)
        <a class="badge text-bg-light border text-decoration-none" href="{{ route('blogs.index', ['tag_id' => $tag['id']]) }}">{{ $tag['name'] }}</a>
      @endforeach
    </div>
    <h1 class="h3">{{ $blog['title'] }}</h1>
    <p class="text-muted small mb-3">
      By <strong>{{ $blog['author_name'] }}</strong>
      &middot; {{ date('M d, Y', strtotime($blog['created_at'])) }}
    </p>
    @if ($blog['description'])
      <p class="lead">{{ $blog['description'] }}</p>
    @endif
    <div class="blog-body border-top pt-3">
      {!! $blog['body'] !!}
    </div>
    <div class="d-flex gap-2 mt-4">
      <a class="btn btn-sm btn-outline-primary" href="{{ route('blogs.edit', $blog['id']) }}">Edit</a>
      <button type="button" class="btn btn-sm btn-outline-danger"
              data-delete-url="{{ route('blogs.destroy', $blog['id']) }}"
              data-delete-type="blog" data-delete-mode="soft"
              data-delete-name="{{ $blog['title'] }}">Delete</button>
    </div>
  </div>
</div>

<h2 class="h5 mb-3">Comments ({{ count($comments) }})</h2>

@foreach ($comments as $comment)
  <div class="card mb-2">
    <div class="card-body py-2">
      <div class="d-flex justify-content-between">
        <span class="small fw-semibold">{{ $comment['user_name'] ?? 'Unknown' }}
          <span class="text-muted fw-normal">&middot; {{ \App\Support\TimeAgo::from($comment['created_at'] ?? null) }}</span>
        </span>
        <button type="button" class="btn btn-sm btn-link text-danger p-0"
                data-delete-url="{{ route('comments.destroy', $comment['id']) }}"
                data-delete-type="comment" data-delete-mode="permanent"
                data-delete-name="{{ $comment['user_name'] ?? 'this comment' }}'s comment">Delete</button>
      </div>
      <p class="mb-0 mt-1">{{ $comment['body'] }}</p>
    </div>
  </div>
@endforeach

<div class="card mt-4">
  <div class="card-body">
    <h3 class="h6">Add a comment</h3>
    <form method="POST" action="{{ route('comments.store', $blog['id']) }}">
      @csrf
      <div class="row g-2">
        <div class="col-md-4">
          <label class="form-label" for="comment_user">Comment as</label>
          <select class="form-select @error('user_id') is-invalid @enderror" id="comment_user" name="user_id">
            <option value="">Choose user...</option>
            @foreach ($users as $u)
              <option value="{{ $u['id'] }}" @selected(old('user_id') == $u['id'])>{{ $u['name'] }}</option>
            @endforeach
          </select>
          @error('user_id')<div class="invalid-feedback">{{ $message }}</div>@enderror
        </div>
      </div>
      <div class="mt-2">
        <textarea class="form-control @error('body') is-invalid @enderror" name="body" rows="3"
                  maxlength="1000" placeholder="Write a comment...">{{ old('body') }}</textarea>
        @error('body')<div class="invalid-feedback">{{ $message }}</div>@enderror
      </div>
      <button type="submit" class="btn btn-primary mt-2">Post comment</button>
    </form>
  </div>
</div>

@include('partials.delete_modal')
@endsection
