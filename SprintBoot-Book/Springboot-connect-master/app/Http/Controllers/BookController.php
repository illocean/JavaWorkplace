<?php

namespace App\Http\Controllers;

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
}