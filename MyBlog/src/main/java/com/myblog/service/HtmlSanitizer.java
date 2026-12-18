package com.myblog.service;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

/**
 * Cleans user supplied rich text with jsoup before it is stored or shown.
 * Scripts, event handler attributes and javascript: URLs are stripped.
 */
@Component
public class HtmlSanitizer {

    private static final Safelist BLOG_SAFELIST = Safelist.relaxed()
            .addTags("s", "strike", "del", "ins", "u", "hr")
            .addAttributes("a", "href", "title", "target", "rel")
            .addProtocols("a", "href", "http", "https", "mailto");

    public String clean(String html) {
        if (html == null) {
            return "";
        }
        return Jsoup.clean(html, BLOG_SAFELIST);
    }
}
