<?php

namespace App\Http\Controllers;

use App\Support\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\View\View;

class TrashController extends Controller
{
    public function index(): View
    {
        return view('trash.index', [
            'users' => MyBlogApi::get('/api/trash/users')['data'],
            'blogs' => MyBlogApi::get('/api/trash/blogs')['data'],
        ]);
    }

    public function restoreUser(int $id): RedirectResponse
    {
        $resp = MyBlogApi::post("/api/trash/users/{$id}/restore");

        if ($resp['status'] !== 200) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('users.index')->with('success', 'User restored');
    }

    public function restoreBlog(int $id): RedirectResponse
    {
        $resp = MyBlogApi::post("/api/trash/blogs/{$id}/restore");

        if ($resp['status'] !== 200) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('blogs.index')->with('success', 'Blog restored');
    }

    public function destroyUser(int $id): RedirectResponse
    {
        $resp = MyBlogApi::delete("/api/trash/users/{$id}");

        if ($resp['status'] !== 204) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('trash.index')->with('success', 'User permanently deleted');
    }

    public function destroyBlog(int $id): RedirectResponse
    {
        $resp = MyBlogApi::delete("/api/trash/blogs/{$id}");

        if ($resp['status'] !== 204) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('trash.index')->with('success', 'Blog permanently deleted');
    }
}
