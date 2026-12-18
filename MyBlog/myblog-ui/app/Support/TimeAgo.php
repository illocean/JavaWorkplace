<?php

namespace App\Support;

class TimeAgo
{
    /** "5 minutes ago" style text from an API timestamp. */
    public static function from(?string $timestamp): string
    {
        if (!$timestamp) {
            return '';
        }

        $seconds = time() - strtotime($timestamp);

        if ($seconds < 60) {
            return 'just now';
        }

        $units = [
            ['year', 31536000],
            ['month', 2592000],
            ['week', 604800],
            ['day', 86400],
            ['hour', 3600],
            ['minute', 60],
        ];

        foreach ($units as [$name, $size]) {
            if ($seconds >= $size) {
                $count = (int) floor($seconds / $size);

                return $count . ' ' . $name . ($count == 1 ? '' : 's') . ' ago';
            }
        }

        return 'just now';
    }
}
