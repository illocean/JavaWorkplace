package com.myblog.web.ui;

import com.myblog.web.ui.view.PageLinkVm;
import com.myblog.web.ui.view.PagerVm;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** Builds the numbered page links for the list screens. */
final class Pagers {

    private Pagers() {
    }

    static PagerVm build(int currentPage, int totalPages, IntFunction<String> urlForPage) {
        List<PageLinkVm> links = new ArrayList<>();
        for (int p = 1; p <= totalPages; p++) {
            links.add(new PageLinkVm(p, urlForPage.apply(p), p == currentPage));
        }
        String prevUrl = totalPages > 0 && currentPage > 1
                ? urlForPage.apply(Math.min(currentPage - 1, totalPages))
                : null;
        String nextUrl = currentPage < totalPages ? urlForPage.apply(currentPage + 1) : null;
        return new PagerVm(currentPage, totalPages, links, prevUrl, nextUrl);
    }
}
