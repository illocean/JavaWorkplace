<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light">
    <title>Edit book | Bookshelf</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"
        integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link
        href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&family=Literata:opsz,wght@7..72,600&display=swap"
        rel="stylesheet">
    <style>
        :root {
            --ink: #20342f;
            --muted: #65756e;
            --paper: #f3f6f1;
            --green: #245846;
            --green-soft: #e4efe8;
            --coral: #c65e48;
            --line: #e2e8e1;
        }

        body {
            min-height: 100vh;
            color: var(--ink);
            background: var(--paper);
            font-family: "DM Sans", system-ui, sans-serif;
        }

        .page-wrap {
            max-width: 760px;
            margin: 0 auto;
            padding: 40px 20px 80px;
        }

        .page-title {
            font-family: "Literata", Georgia, serif;
            font-weight: 600;
            margin: 0;
        }

        .muted {
            color: var(--muted);
        }

        .book-form {
            background: #fff;
            border: 1px solid var(--line);
            border-radius: 16px;
            padding: 24px;
        }

        .book-form label {
            font-weight: 600;
            font-size: .9rem;
        }

        .book-form .form-control {
            border-radius: 10px;
        }

        .alert {
            border-radius: 12px;
        }
    </style>
</head>

<body>
    <div class="page-wrap">
        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
            <h1 class="page-title">Edit book</h1>
            <a href="{{ route('books.index') }}" class="btn btn-outline-secondary btn-sm">Back to all</a>
        </div>

        @if ($errors->any())
            <div class="alert alert-danger">
                <ul class="mb-0">
                    @foreach ($errors->all() as $error)
                        <li>{{ $error }}</li>
                    @endforeach
                </ul>
            </div>
        @endif

        <form method="POST" action="{{ route('books.update', $book['id']) }}" class="book-form">
            @csrf
            @method('PUT')
            <div class="row g-3">
                <div class="col-md-6">
                    <label for="isbn" class="form-label">ISBN</label>
                    <input id="isbn" name="isbn" type="text"
                        class="form-control @error('isbn') is-invalid @enderror"
                        value="{{ old('isbn', $book['isbn']) }}" required>
                    @error('isbn')
                        <div class="invalid-feedback">{{ $message }}</div>
                    @enderror
                </div>
                <div class="col-md-6">
                    <label for="title" class="form-label">Title</label>
                    <input id="title" name="title" type="text"
                        class="form-control @error('title') is-invalid @enderror"
                        value="{{ old('title', $book['title']) }}" required>
                    @error('title')
                        <div class="invalid-feedback">{{ $message }}</div>
                    @enderror
                </div>
                <div class="col-md-6">
                    <label for="author" class="form-label">Author</label>
                    <input id="author" name="author" type="text"
                        class="form-control @error('author') is-invalid @enderror"
                        value="{{ old('author', $book['author']) }}" required>
                    @error('author')
                        <div class="invalid-feedback">{{ $message }}</div>
                    @enderror
                </div>
                <div class="col-md-3">
                    <label for="price" class="form-label">Price (PHP)</label>
                    <input id="price" name="price" type="number" step="0.01" min="0"
                        class="form-control @error('price') is-invalid @enderror"
                        value="{{ old('price', $book['price']) }}" required>
                    @error('price')
                        <div class="invalid-feedback">{{ $message }}</div>
                    @enderror
                </div>
                <div class="col-md-3">
                    <label for="quantity" class="form-label">Quantity</label>
                    <input id="quantity" name="quantity" type="number" min="0" step="1"
                        class="form-control @error('quantity') is-invalid @enderror"
                        value="{{ old('quantity', $book['quantity']) }}" required>
                    @error('quantity')
                        <div class="invalid-feedback">{{ $message }}</div>
                    @enderror
                </div>
                <div class="col-md-6">
                    <label for="publishedOn" class="form-label">Published on (yyyy-MM-dd)</label>
                    <input id="publishedOn" name="publishedOn" type="date"
                        class="form-control @error('publishedOn') is-invalid @enderror"
                        value="{{ old('publishedOn', $book['publishedOn']) }}" required>
                    @error('publishedOn')
                        <div class="invalid-feedback">{{ $message }}</div>
                    @enderror
                </div>
            </div>
            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-success">Save changes</button>
                <a href="{{ route('books.index') }}" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</body>

</html>
