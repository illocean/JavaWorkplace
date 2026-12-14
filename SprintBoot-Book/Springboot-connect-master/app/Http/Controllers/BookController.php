<?php

namespace App\Http\Controllers;

use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Http;
use Illuminate\View\View;

class BookController extends Controller
{

    private string $apiUrl;

    public function __construct()
    {
        $this->apiUrl = config('services.books.url');
        ; // galing sa BOOKS_API_URL
    }

    public function index(): View
    {

        $books = Http::acceptJson()
            ->timeout(10)
            ->get($this->apiUrl . '/books')
            ->throw()
            ->json();

        /*$books = [
            [
                'isbn' => '978-971-0001',
                'title' => 'Noli Me Tangere',
                'author' => 'Jose Rizal',
                'price' => 350.00,
                'publishedOn' => '1887-03-21',
                'quantity' => 10,
            ],
        ];*/

        return view('books.index', compact('books'));
    }

    public function search(Request $request): View
    {
        $validated = $request->validate([
            'author' => ['required', 'string'],
        ]);

        $books = Http::acceptJson()
            ->timeout(10)
            ->get($this->apiUrl . '/books/search', [
                'author' => $validated['author'],
            ])
            ->throw()
            ->json();

        return view('books.index', compact('books'));
    }

    public function create(): View
    {
        return view('books.create');
    }

    public function store(Request $request): RedirectResponse
    {
        $validated = $request->validate($this->bookRules());

        $response = Http::acceptJson()
            ->timeout(10)
            ->post($this->apiUrl . '/books', $this->bookPayload($validated));

        if ($response->status() === 409) {
            return back()->withErrors(['isbn' => 'ISBN already exists.'])->withInput();
        }

        $response->throw();

        return redirect()->route('books.index')->with('success', 'Book added.');
    }

    public function show(int $id): View
    {
        $response = Http::acceptJson()->timeout(10)->get($this->apiUrl . '/books/' . $id);

        if ($response->status() === 404) {
            abort(404);
        }

        $book = $response->throw()->json();

        return view('books.show', compact('book'));
    }

    public function edit(int $id): View
    {
        $response = Http::acceptJson()->timeout(10)->get($this->apiUrl . '/books/' . $id);

        if ($response->status() === 404) {
            abort(404);
        }

        $book = $response->throw()->json();

        return view('books.edit', compact('book'));
    }

    public function update(Request $request, int $id): RedirectResponse
    {
        $validated = $request->validate($this->bookRules());

        $response = Http::acceptJson()
            ->timeout(10)
            ->put($this->apiUrl . '/books/' . $id, $this->bookPayload($validated));

        if ($response->status() === 404) {
            abort(404);
        }

        if ($response->status() === 409) {
            return back()->withErrors(['isbn' => 'ISBN already exists.'])->withInput();
        }

        $response->throw();

        return redirect()->route('books.index')->with('success', 'Book updated.');
    }

    public function destroy(int $id): RedirectResponse
    {
        $response = Http::acceptJson()->timeout(10)->delete($this->apiUrl . '/books/' . $id);

        if ($response->status() === 404) {
            return back()->withErrors(['delete' => 'Book not found.']);
        }

        $response->throw();

        return redirect()->route('books.index')->with('success', 'Book deleted.');
    }

    private function bookRules(): array
    {
        return [
            'isbn' => ['required', 'string'],
            'title' => ['required', 'string'],
            'author' => ['required', 'string'],
            'price' => ['required', 'numeric', 'min:0'],
            'publishedOn' => ['required', 'date'],
            'quantity' => ['required', 'integer', 'min:0'],
        ];
    }

    private function bookPayload(array $validated): array
    {
        return [
            'isbn' => $validated['isbn'],
            'title' => $validated['title'],
            'author' => $validated['author'],
            'price' => (float) $validated['price'],
            'publishedOn' => $validated['publishedOn'],
            'quantity' => (int) $validated['quantity'],
        ];
    }
}
