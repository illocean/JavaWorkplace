<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light">
    <title>{{ $book['title'] }} | Bookshelf</title>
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

        .book-card {
            background: #fff;
            border: 1px solid var(--line);
            border-radius: 16px;
            padding: 24px;
        }

        .book-card dt {
            color: var(--muted);
            font-size: .85rem;
            text-transform: uppercase;
            letter-spacing: .04em;
        }

        .book-card dd {
            font-size: 1.05rem;
            margin: 0 0 16px;
        }

        .alert {
            border-radius: 12px;
        }
    </style>
</head>

<body>
    <div class="page-wrap">
        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
            <h1 class="page-title">Book details</h1>
            <div class="d-flex gap-2">
                <a href="{{ route('books.edit', $book['id']) }}" class="btn btn-success btn-sm">Edit</a>
                <a href="{{ route('books.index') }}" class="btn btn-outline-secondary btn-sm">Back to all</a>
            </div>
        </div>

        <div class="book-card">
            <p class="muted mb-1">ISBN {{ $book['isbn'] }}</p>
            <h2 class="page-title mb-1">{{ $book['title'] }}</h2>
            <p class="muted mb-3">by {{ $book['author'] }}</p>

            <dl class="row row-cols-2 g-3 mb-0">
                <div class="col">
                    <dt>Price</dt>
                    <dd>PHP {{ number_format((float) $book['price'], 2) }}</dd>
                </div>
                <div class="col">
                    <dt>Published</dt>
                    <dd>{{ \Illuminate\Support\Carbon::parse($book['publishedOn'])->format('F j, Y') }}</dd>
                </div>
                <div class="col">
                    <dt>Quantity</dt>
                    <dd>{{ $book['quantity'] }} copies</dd>
                </div>
                <div class="col">
                    <dt>Years since published</dt>
                    <dd>{{ $book['yearsSincePublished'] }}</dd>
                </div>
            </dl>
        </div>

        <form method="POST" action="{{ route('books.destroy', $book['id']) }}" class="mt-4"
            onsubmit="return confirm('Delete "{{ $book['title'] }}"?');">
            @csrf
            @method('DELETE')
            <button type="submit" class="btn btn-outline-danger">Delete book</button>
        </form>
    </div>
</body>

</html>
