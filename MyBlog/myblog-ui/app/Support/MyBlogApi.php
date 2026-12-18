<?php

namespace App\Support;

use Illuminate\Support\Facades\Http;

/**
 * Small client for the MyBlog Spring Boot REST API.
 * Every call returns ['status' => httpStatus, 'data' => decodedJsonArray].
 */
class MyBlogApi
{
    public static function get(string $path, array $query = []): array
    {
        $response = Http::acceptJson()->get(config('myblog.api_url') . $path, $query);

        return ['status' => $response->status(), 'data' => $response->json() ?? []];
    }

    public static function post(string $path, array $json = []): array
    {
        return self::send('post', $path, $json);
    }

    public static function put(string $path, array $json = []): array
    {
        return self::send('put', $path, $json);
    }

    public static function delete(string $path): array
    {
        return self::send('delete', $path);
    }

    private static function send(string $method, string $path, array $json = []): array
    {
        $response = Http::acceptJson()->{$method}(config('myblog.api_url') . $path, $json);

        return ['status' => $response->status(), 'data' => $response->json() ?? []];
    }
}
