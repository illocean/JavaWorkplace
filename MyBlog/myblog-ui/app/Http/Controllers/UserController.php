<?php

namespace App\Http\Controllers;

use App\Support\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\View\View;

class UserController extends Controller
{
    public function index(): View
    {
        $resp = MyBlogApi::get('/api/users', array_filter([
            'q'         => request('q'),
            'status_id' => request('status_id'),
            'page'      => request('page'),
        ]));
        $this->abortIfMissing($resp);

        return view('users.index', [
            'result'   => $resp['data'],
            'statuses' => MyBlogApi::get('/api/statuses')['data'],
        ]);
    }

    public function create(): View
    {
        return view('users.form', [
            'user'     => null,
            'statuses' => MyBlogApi::get('/api/statuses')['data'],
        ]);
    }

    public function store(): RedirectResponse
    {
        $data = request()->validate([
            'name'      => 'required|string|max:255',
            'email'     => 'required|email|max:255',
            'status_id' => 'nullable|integer',
        ]);

        $resp = MyBlogApi::post('/api/users', $data);

        if ($resp['status'] !== 201) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('users.index')->with('success', 'User saved');
    }

    public function edit(int $id): View
    {
        $resp = MyBlogApi::get("/api/users/{$id}");
        $this->abortIfMissing($resp);

        return view('users.form', [
            'user'     => $resp['data'],
            'statuses' => MyBlogApi::get('/api/statuses')['data'],
        ]);
    }

    public function update(int $id): RedirectResponse
    {
        $data = request()->validate([
            'name'      => 'required|string|max:255',
            'email'     => 'required|email|max:255',
            'status_id' => 'nullable|integer',
        ]);

        $resp = MyBlogApi::put("/api/users/{$id}", $data);

        if ($resp['status'] !== 200) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('users.index')->with('success', 'User updated');
    }

    public function destroy(int $id): RedirectResponse
    {
        $resp = MyBlogApi::delete("/api/users/{$id}");

        if ($resp['status'] !== 204) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('users.index')->with('success', 'User moved to trash');
    }

    /** Abort with the API's status when a record was not found (404) or the request was bad. */
    private function abortIfMissing(array $resp): void
    {
        abort_unless(in_array($resp['status'], [200, 201, 204]), $resp['status'] ?: 502);
    }
}
