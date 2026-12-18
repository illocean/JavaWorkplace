<?php

namespace App\Http\Controllers;

use App\Support\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\View\View;

class BlogController extends Controller
{
    public function index(): View
    {
        $resp = MyBlogApi::get('/api/blogs', array_filter([
            'q'           => request('q'),
            'author_id'   => request('author_id'),
            'category_id' => request('category_id'),
            'tag_id'      => request('tag_id'),
            'page'        => request('page'),
        ]));
        $this->abortIfMissing($resp);

        $tagId = request('tag_id');
        $tag   = $tagId ? MyBlogApi::get("/api/tags") : null;

        return view('blogs.index', [
            'result'     => $resp['data'],
            'authors'    => MyBlogApi::get('/api/users/options')['data'],
            'categories' => MyBlogApi::get('/api/categories')['data'],
            'tagId'      => $tagId,
            'tagName'    => $this->tagName($tagId),
        ]);
    }

    public function create(): View
    {
        return view('blogs.form', [
            'blog'       => null,
            'authors'    => MyBlogApi::get('/api/users/options')['data'],
            'categories' => MyBlogApi::get('/api/categories')['data'],
            'tags'       => MyBlogApi::get('/api/tags')['data'],
        ]);
    }

    public function store(): RedirectResponse
    {
        $resp = MyBlogApi::post('/api/blogs', $this->blogPayload());

        if ($resp['status'] !== 201) {
            return $this->backWithApiErrors($resp);
        }

        $blogId = $resp['data']['id'];

        return redirect()->route('blogs.show', $blogId)->with('success', 'Blog published');
    }

    public function show(int $id): View
    {
        $resp = MyBlogApi::get("/api/blogs/{$id}");
        $this->abortIfMissing($resp);

        return view('blogs.show', [
            'blog'     => $resp['data'],
            'comments' => MyBlogApi::get("/api/blogs/{$id}/comments")['data'],
            'users'    => MyBlogApi::get('/api/users/options')['data'],
        ]);
    }

    public function edit(int $id): View
    {
        $resp = MyBlogApi::get("/api/blogs/{$id}");
        $this->abortIfMissing($resp);

        return view('blogs.form', [
            'blog'       => $resp['data'],
            'authors'    => MyBlogApi::get('/api/users/options')['data'],
            'categories' => MyBlogApi::get('/api/categories')['data'],
            'tags'       => MyBlogApi::get('/api/tags')['data'],
        ]);
    }

    public function update(int $id): RedirectResponse
    {
        $resp = MyBlogApi::put("/api/blogs/{$id}", $this->blogPayload());

        if ($resp['status'] !== 200) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('blogs.show', $id)->with('success', 'Blog updated');
    }

    public function destroy(int $id): RedirectResponse
    {
        $resp = MyBlogApi::delete("/api/blogs/{$id}");

        if ($resp['status'] !== 204) {
            return $this->backWithApiErrors($resp);
        }

        return redirect()->route('blogs.index')->with('success', 'Blog moved to trash');
    }

    /** Build the JSON body the blog API expects from the form fields. */
    private function blogPayload(): array
    {
        return [
            'user_id'     => request('user_id') ?: null,
            'category_id' => request('category_id') ?: null,
            'title'       => (string) request('title'),
            'description' => request('description') ?: null,
            'body'        => (string) request('body'),
            'tag_ids'     => array_map('intval', (array) request('tag_ids', [])),
        ];
    }

    private function tagName(?int $tagId): ?string
    {
        if (!$tagId) {
            return null;
        }

        $tags = MyBlogApi::get('/api/tags')['data'];

        foreach ($tags as $tag) {
            if ($tag['id'] == $tagId) {
                return $tag['name'];
            }
        }

        return null;
    }

    private function abortIfMissing(array $resp): void
    {
        abort_unless(in_array($resp['status'], [200, 201, 204]), $resp['status'] ?: 502);
    }
}
