<?php

namespace App\Http\Controllers;

abstract class Controller
{
    /**
     * Send the API's field errors (400/409) back to the form.
     * Falls back to a generic "api" error when the response has no field errors.
     */
    protected function backWithApiErrors(array $response)
    {
        $errors = $response['data']['errors'] ?? [];

        if (empty($errors)) {
            $errors = ['api' => $response['data']['message'] ?? 'Request failed'];
        }

        return redirect()->back()->withInput()->withErrors($errors);
    }
}
