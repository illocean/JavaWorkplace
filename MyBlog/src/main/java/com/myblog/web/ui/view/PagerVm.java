package com.myblog.web.ui.view;

import java.util.List;

public record PagerVm(int page, int totalPages, List<PageLinkVm> links, String prevUrl, String nextUrl) {
}
