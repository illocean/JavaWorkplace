<?php

namespace App\Http\Controllers;

use App\Support\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\View\View;

class CommentController extends Controller
{
    /** POST /blogs/{blogId}/comments */
    public function store(int $blogId): RedirectResponse
    {
        $data = request()->validate([
            'user_id' => 'required|integer',
            'body'    => 'required|string|max:1000',
        ]);

        $resp = MyBlogApi::post("/api/blogs/{$blogId}/comments", $data);

        if ($resp['status'] !== 201) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('blogs.show', $blogId)->with('success', 'Comment posted');
    }

    /** DELETE /comments/{id} */
    public function destroy(int $id): RedirectResponse
    {
        $resp = MyBlogApi::delete("/api/comments/{$id}");

        if ($resp['status'] !== 204) {
            return $this->backWithApiErrors($resp);
        }

        return back()->with('success', 'Comment deleted');
    }
}
