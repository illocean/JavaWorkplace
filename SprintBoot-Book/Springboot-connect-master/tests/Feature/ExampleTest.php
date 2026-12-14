<?php

namespace Tests\Feature;

// use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class ExampleTest extends TestCase
{
    /**
     * A basic test example.
     */
    public function test_the_application_returns_a_successful_response(): void
    {
        $response = $this->get('/');

        $response->assertStatus(200);
    }

    public function test_the_bookshelf_displays_book_details_in_a_bootstrap_card(): void
    {
        $this->get('/')
            ->assertOk()
            ->assertSee('card book-card', false)
            ->assertSee('978-971-0001')
            ->assertSee('Noli Me Tangere')
            ->assertSee('Jose Rizal')
            ->assertSee('PHP 350.00')
            ->assertSee('March 21, 1887')
            ->assertSee('10 copies');
    }
}
