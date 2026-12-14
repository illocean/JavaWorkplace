<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light">
    <title>Bookshelf | {{ config('app.name', 'Laravel') }}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&family=Literata:opsz,wght@7..72,600&display=swap" rel="stylesheet">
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
            background: linear-gradient(135deg, #edf4ee 0%, #f8f7f0 52%, #f2f5ef 100%);
            font-family: 'DM Sans', sans-serif;
        }

        .catalog-shell {
            max-width: 1080px;
            padding-top: 72px;
            padding-bottom: 80px;
        }

        .brand-mark {
            display: grid;
            width: 48px;
            height: 48px;
            flex: 0 0 48px;
            place-items: center;
            border-radius: 14px 14px 14px 4px;
            color: white;
            background: var(--green);
            font-family: 'Literata', serif;
            font-size: 24px;
        }

        .eyebrow,
        .fact-label {
            color: var(--muted);
            font-size: 11px;
            font-weight: 700;
            text-transform: uppercase;
        }

        .eyebrow {
            margin-bottom: 8px;
        }

        .page-title,
        .book-title {
            font-family: 'Literata', serif;
            font-weight: 600;
        }

        .page-title {
            margin: 0;
            font-size: 34px;
        }

        .collection-count {
            color: var(--muted);
            font-size: 14px;
        }

        .book-card {
            overflow: hidden;
            border: 1px solid var(--line);
            border-radius: 8px;
            background: rgba(255, 255, 255, 0.94);
            box-shadow: 0 14px 34px rgba(32, 52, 47, 0.07);
            animation: arrive 420ms ease-out both;
        }

        .book-card::before {
            display: block;
            height: 5px;
            background: linear-gradient(90deg, var(--green) 0 72%, #e8bc69 72% 88%, var(--coral) 88%);
            content: '';
        }

        .book-card .card-body {
            padding: 28px;
        }

        .book-meta {
            color: var(--muted);
            font-size: 12px;
        }

        .stock-badge {
            color: var(--green);
            background: var(--green-soft);
            font-size: 11px;
            font-weight: 700;
        }

        .title-block {
            min-height: 126px;
            padding-top: 28px;
        }

        .book-title {
            margin: 0 0 8px;
            font-size: 25px;
            line-height: 1.25;
        }

        .book-author {
            margin: 0;
            color: var(--muted);
        }

        .facts {
            padding-top: 20px;
            border-top: 1px solid var(--line);
        }

        .fact-label {
            margin-bottom: 5px;
        }

        .fact-value {
            margin: 0;
            font-size: 15px;
            font-weight: 600;
        }

        .card-actions {
            padding-top: 18px;
            border-top: 1px solid var(--line);
        }

        @keyframes arrive {
            from { opacity: 0; transform: translateY(8px); }
            to { opacity: 1; transform: translateY(0); }
        }

        @media (max-width: 575.98px) {
            .catalog-shell {
                padding-top: 40px;
                padding-bottom: 48px;
            }

            .book-card .card-body {
                padding: 22px;
            }
        }

        @media (prefers-reduced-motion: reduce) {
            *, *::before, *::after {
                animation-duration: 0.01ms !important;
                animation-iteration-count: 1 !important;
                scroll-behavior: auto !important;
            }
        }
    </style>
</head>
<body>
    <main class="container catalog-shell">
        <header class="d-flex align-items-center gap-3 mb-4">
            <div class="brand-mark" aria-hidden="true">B</div>
            <div class="me-auto">
                <p class="eyebrow">BOOK COLLECTION</p>
                <h1 class="page-title">Bookshelf</h1>
                <p class="collection-count mb-0 mt-1">{{ count($books) }} {{ \Illuminate\Support\Str::plural('title', count($books)) }}</p>
            </div>
            <a href="{{ route('books.create') }}" class="btn btn-success">Add book</a>
        </header>

        <form method="GET" action="{{ route('books.search') }}" class="mb-4">
            <div class="input-group">
                <input type="search" name="author" class="form-control" placeholder="Search by author..." value="{{ request('author') }}" required>
                <button type="submit" class="btn btn-success">Search</button>
                <a href="{{ route('books.index') }}" class="btn btn-outline-secondary">Clear</a>
            </div>
            @error('author')
                <div class="text-danger small mt-1">{{ $message }}</div>
            @enderror
        </form>

        <section class="row row-cols-1 row-cols-md-2 g-4" aria-label="Books">
            @forelse ($books as $book)
                <article class="col">
                    <div class="card book-card h-100">
                        <div class="card-body">
                            <div class="d-flex justify-content-between align-items-center gap-3">
                                <span class="badge rounded-pill stock-badge">In stock - {{ $book['quantity'] }}</span>
                                <span class="book-meta">ISBN {{ $book['isbn'] }}</span>
                            </div>

                            <div class="title-block">
                                <p class="eyebrow">FEATURED TITLE</p>
                                <h2 class="book-title">{{ $book['title'] }}</h2>
                                <p class="book-author">by {{ $book['author'] }}</p>
                            </div>

                            <dl class="row row-cols-2 g-3 facts mb-0">
                                <div class="col">
                                    <dt class="fact-label">Price</dt>
                                    <dd class="fact-value">PHP {{ number_format((float) $book['price'], 2) }}</dd>
                                </div>
                                <div class="col">
                                    <dt class="fact-label">Published</dt>
                                    <dd class="fact-value">{{ \Illuminate\Support\Carbon::parse($book['publishedOn'])->format('F j, Y') }}</dd>
                                </div>
                                <div class="col">
                                    <dt class="fact-label">Quantity</dt>
                                    <dd class="fact-value">{{ $book['quantity'] }} copies</dd>
                                </div>
                            </dl>

                            <div class="card-actions d-flex gap-2">
                                <a href="{{ route('books.show', $book['id']) }}" class="btn btn-sm btn-outline-secondary">View</a>
                                <a href="{{ route('books.edit', $book['id']) }}" class="btn btn-sm btn-outline-secondary">Edit</a>
                            </div>
                        </div>
                    </div>
                </article>
            @empty
                <div class="col-12">
                    <p class="text-secondary mb-0">No books to display.</p>
                </div>
            @endforelse
        </section>
    </main>
</body>
</html>