@extends('layouts.app')

@section('title', 'Blogs')

@section('content')
<div class="d-flex justify-content-between align-items-center mb-3">
  <h1>Blogs</h1>
  <a class="btn btn-primary" href="{{ route('blogs.create') }}">+ New blog</a>
</div>

<form method="GET" action="{{ route('blogs.index') }}" class="row g-2 align-items-end mb-3">
  <div class="col-md-4">
    <label class="form-label" for="q">Search titles</label>
    <input type="text" class="form-control" id="q" name="q" value="{{ request('q') }}" placeholder="Search blog titles">
  </div>
  <div class="col-md-3">
    <label class="form-label" for="author_id">Author</label>
    <select class="form-select" id="author_id" name="author_id">
      <option value="">All authors</option>
      @foreach ($authors as $a)
        <option value="{{ $a['id'] }}" @selected(request('author_id') == $a['id'])>{{ $a['name'] }}</option>
      @endforeach
    </select>
  </div>
  <div class="col-md-3">
    <label class="form-label" for="category_id">Category</label>
    <select class="form-select" id="category_id" name="category_id">
      <option value="">All categories</option>
      @foreach ($categories as $c)
        <option value="{{ $c['id'] }}" @selected(request('category_id') == $c['id'])>{{ $c['name'] }}</option>
      @endforeach
    </select>
  </div>
  <div class="col-md-2 d-flex gap-2">
    <button type="submit" class="btn btn-primary">Filter</button>
    <a href="{{ route('blogs.index') }}" class="btn btn-outline-secondary">Reset</a>
  </div>
</form>

@if ($tagId)
<div class="alert alert-info d-flex justify-content-between align-items-center mb-3">
  <span>Filtered by tag: <strong class="badge text-bg-primary">{{ $tagName }}</strong></span>
  <a href="{{ route('blogs.index', request()->only('q', 'author_id', 'category_id')) }}" class="btn btn-sm btn-outline-secondary">Clear tag filter</a>
</div>
@endif

<div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-3" id="blogCards">
  @forelse ($result['items'] as $blog)
    <div class="col">
      <div class="card h-100">
        @if ($blog['category_name'])
          <div class="badge text-bg-primary m-2">{{ $blog['category_name'] }}</div>
        @endif
        <div class="card-body">
          <h5 class="card-title"><a href="{{ route('blogs.show', $blog['id']) }}">{{ $blog['title'] }}</a></h5>
          <p class="card-text text-muted small">
            {{ strlen($blog['description'] ?? '') > 90 ? substr($blog['description'] ?? '', 0, 90) . '…' : ($blog['description'] ?? '') }}
          </p>
        </div>
        <div class="card-footer bg-white border-0 pb-3">
          <div class="d-flex justify-content-between small text-muted">
            <span class="fw-medium">{{ $blog['author_name'] }}</span>
            <span>{{ date('M d, Y', strtotime($blog['created_at'])) }}</span>
          </div>
          <div class="d-flex gap-2 mt-2">
            <a class="btn btn-sm btn-outline-primary" href="{{ route('blogs.edit', $blog['id']) }}">Edit</a>
            <button type="button" class="btn btn-sm btn-outline-danger"
                    data-delete-url="{{ route('blogs.destroy', $blog['id']) }}"
                    data-delete-type="blog" data-delete-mode="soft"
                    data-delete-name="{{ $blog['title'] }}">Delete</button>
          </div>
        </div>
      </div>
    </div>
  @empty
    <div class="col-12"><div class="card"><div class="card-body text-center text-muted py-5">No blogs found</div></div></div>
  @endforelse
</div>

@include('partials.pager', ['page' => $result, 'baseUrl' => route('blogs.index'), 'query' => request()->only('q', 'author_id', 'category_id', 'tag_id')])
@include('partials.delete_modal')
@endsection
