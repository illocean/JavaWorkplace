{{-- Numbered pagination links that keep the current search/filter values. --}}
@php($currentPage = $page['page'] ?? 1)
@php($totalPages = $page['total_pages'] ?? 1)
@if ($totalPages > 1)
<nav class="mt-3" aria-label="Pagination">
    <ul class="pagination justify-content-center">
        <li class="page-item {{ $currentPage <= 1 ? 'disabled' : '' }}">
            <a class="page-link" href="{{ $baseUrl . '?' . http_build_query(array_merge($query, ['page' => $currentPage - 1])) }}">Previous</a>
        </li>
        @for ($p = 1; $p <= $totalPages; $p++)
            <li class="page-item {{ $p === $currentPage ? 'active' : '' }}">
                <a class="page-link" href="{{ $baseUrl . '?' . http_build_query(array_merge($query, ['page' => $p])) }}">{{ $p }}</a>
            </li>
        @endfor
        <li class="page-item {{ $currentPage >= $totalPages ? 'disabled' : '' }}">
            <a class="page-link" href="{{ $baseUrl . '?' . http_build_query(array_merge($query, ['page' => $currentPage + 1])) }}">Next</a>
        </li>
    </ul>
</nav>
@endif
