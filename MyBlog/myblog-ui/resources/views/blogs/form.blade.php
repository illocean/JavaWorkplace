@extends('layouts.app')

@section('title', $blog ? 'Edit blog' : 'New blog')

@section('content')
<div class="row justify-content-center">
  <div class="col-lg-9">
    <h1 class="h3 mb-3">{{ $blog ? 'Edit blog' : 'New blog' }}</h1>

    <form method="POST" action="{{ $blog ? route('blogs.update', $blog['id']) : route('blogs.store') }}">
      @if ($blog) @method('PUT') @endif
      @csrf

      <div class="row g-3">
        <div class="col-md-8">
          <label class="form-label" for="title">Title <span class="text-danger">*</span></label>
          <input type="text" class="form-control @error('title') is-invalid @enderror" id="title" name="title"
                 value="{{ old('title', $blog['title'] ?? '') }}" maxlength="255">
          @error('title')<div class="invalid-feedback">{{ $message }}</div>@enderror
        </div>
        <div class="col-md-4">
          <label class="form-label" for="user_id">Author <span class="text-danger">*</span></label>
          <select class="form-select @error('user_id') is-invalid @enderror" id="user_id" name="user_id">
            <option value="">Choose author...</option>
            @foreach ($authors as $a)
              <option value="{{ $a['id'] }}" @selected(old('user_id', $blog['author_id'] ?? '') == $a['id'])>{{ $a['name'] }}</option>
            @endforeach
          </select>
          @error('user_id')<div class="invalid-feedback">{{ $message }}</div>@enderror
        </div>
      </div>

      <div class="mt-3">
        <label class="form-label" for="description">Description</label>
        <textarea class="form-control @error('description') is-invalid @enderror" id="description" name="description"
                  rows="2" maxlength="255">{{ old('description', $blog['description'] ?? '') }}</textarea>
        @error('description')<div class="invalid-feedback">{{ $message }}</div>@enderror
      </div>

      <div class="mt-3">
        <label class="form-label" for="category_id">Category</label>
        <select class="form-select @error('category_id') is-invalid @enderror" id="category_id" name="category_id">
          <option value="">No category</option>
          @foreach ($categories as $c)
            <option value="{{ $c['id'] }}" @selected(old('category_id', $blog['category_id'] ?? '') == $c['id'])>{{ $c['name'] }}</option>
          @endforeach
        </select>
        @error('category_id')<div class="invalid-feedback">{{ $message }}</div>@enderror
      </div>

      <div class="mt-3">
        <label class="form-label d-block">Tags</label>
        @forelse ($tags as $tag)
          <div class="form-check form-check-inline">
            <input class="form-check-input" type="checkbox" name="tag_ids[]" id="tag_{{ $tag['id'] }}"
                   value="{{ $tag['id'] }}" @checked(in_array($tag['id'], old('tag_ids', $blog['tag_ids'] ?? [])))>
            <label class="form-check-label" for="tag_{{ $tag['id'] }}">{{ $tag['name'] }}</label>
          </div>
        @empty
          <span class="text-muted small">No tags defined yet.</span>
        @endforelse
      </div>

      <div class="mt-3">
        <label class="form-label">Body <span class="text-danger">*</span></label>
        <div class="border rounded overflow-hidden" id="editor-toolbar-wrap">
          <div class="bg-light border-bottom px-2 py-1" id="editor-toolbar">
            <div class="btn-toolbar" role="toolbar">
              <div class="btn-group btn-group-sm me-2" role="group">
                <button type="button" class="btn btn-outline-secondary" data-cmd="bold" title="Bold"><b>B</b></button>
                <button type="button" class="btn btn-outline-secondary" data-cmd="italic" title="Italic"><i>I</i></button>
                <button type="button" class="btn btn-outline-secondary" data-cmd="strikeThrough" title="Strikethrough"><s>S</s></button>
                <button type="button" class="btn btn-outline-secondary" data-cmd="createLink" title="Link">&#128279;</button>
              </div>
              <div class="btn-group btn-group-sm me-2" role="group">
                <button type="button" class="btn btn-outline-secondary" data-cmd="formatBlock" data-value="h2" title="Heading">H</button>
                <button type="button" class="btn btn-outline-secondary" data-cmd="formatBlock" data-value="blockquote" title="Quote">&#8220;</button>
              </div>
              <div class="btn-group btn-group-sm me-2" role="group">
                <button type="button" class="btn btn-outline-secondary" data-cmd="insertUnorderedList" title="Bullet list">&bull;&#8285;</button>
                <button type="button" class="btn btn-outline-secondary" data-cmd="insertOrderedList" title="Numbered list">1&#8285;</button>
              </div>
              <div class="btn-group btn-group-sm" role="group">
                <button type="button" class="btn btn-outline-secondary" data-cmd="undo" title="Undo">&#8630;</button>
                <button type="button" class="btn btn-outline-secondary" data-cmd="redo" title="Redo">&#8631;</button>
              </div>
            </div>
          </div>
          <div id="body-editor" contenteditable="true" class="p-3 blog-body"
               data-placeholder="Write your blog body here..." style="min-height: 240px;"
               aria-label="Blog body">{{ old('body', $blog['body'] ?? '') }}</div>
        </div>
        <textarea name="body" id="body" class="d-none" required>{{ old('body', $blog['body'] ?? '') }}</textarea>
        @error('body')<div class="invalid-feedback d-block">{{ $message }}</div>@enderror
      </div>

      <div class="d-flex gap-2 mt-4 mb-4">
        <button type="submit" class="btn btn-primary">{{ $blog ? 'Save changes' : 'Publish blog' }}</button>
        <a href="{{ $blog ? route('blogs.show', $blog['id']) : route('blogs.index') }}" class="btn btn-outline-secondary">Cancel</a>
      </div>
    </form>
  </div>
</div>
@endsection

@section('scripts')
<script src="{{ asset('js/editor.js') }}"></script>
@endsection
