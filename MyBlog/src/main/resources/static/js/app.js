/* MyBlog - shared front-end behaviour. Plain JavaScript, no external dependencies. */
(function () {
    "use strict";

    function byId(id) {
        return document.getElementById(id);
    }

    function parseJson(response) {
        return response.text().then(function (text) {
            if (!text) {
                return {};
            }
            try {
                return JSON.parse(text);
            } catch (e) {
                return {};
            }
        });
    }

    function withFlash(url, message) {
        try {
            var u = new URL(url, window.location.origin);
            if (message) {
                u.searchParams.set("flash", message);
            }
            return u.pathname + u.search + u.hash;
        } catch (e) {
            return url;
        }
    }

    function goFlash(url, message) {
        window.location.href = withFlash(url, message);
    }

    function reloadFlash(message) {
        goFlash(window.location.href, message);
    }

    /* ---------------- Form helpers ---------------- */

    function showFormError(form, message) {
        var box = form.querySelector("[data-form-error]");
        if (!box) {
            return;
        }
        if (!message) {
            box.hidden = true;
            box.textContent = "";
            return;
        }
        box.textContent = message;
        box.hidden = false;
    }

    function clearFormErrors(form) {
        form.querySelectorAll(".has-error").forEach(function (el) {
            el.classList.remove("has-error");
        });
        form.querySelectorAll("[data-error-for]").forEach(function (el) {
            el.textContent = "";
        });
        showFormError(form, "");
    }

    function showFieldErrors(form, errors) {
        var unmatched = [];
        Object.keys(errors || {}).forEach(function (field) {
            var message = errors[field];
            var box = form.querySelector('[data-error-for="' + field + '"]');
            if (box) {
                box.textContent = message;
                var group = box.closest("[data-field-group]");
                if (group) {
                    group.classList.add("has-error");
                }
            } else {
                unmatched.push(message);
            }
        });
        return unmatched;
    }

    function fieldValue(form, name) {
        var el = form.elements.namedItem(name);
        if (!el) {
            return "";
        }
        return typeof el.value === "string" ? el.value : "";
    }

    function intOrNull(value) {
        if (value === null || value === undefined) {
            return null;
        }
        var trimmed = String(value).trim();
        if (trimmed === "") {
            return null;
        }
        var parsed = parseInt(trimmed, 10);
        return isNaN(parsed) ? null : parsed;
    }

    function buildPayload(form, kind) {
        if (kind === "user") {
            return {
                name: fieldValue(form, "name").trim(),
                email: fieldValue(form, "email").trim(),
                status_id: intOrNull(fieldValue(form, "status_id"))
            };
        }
        if (kind === "blog") {
            var area = byId("editorArea");
            var tagIds = Array.prototype.slice
                .call(form.querySelectorAll('input[name="tag_ids"]:checked'))
                .map(function (cb) { return parseInt(cb.value, 10); })
                .filter(function (n) { return !isNaN(n); });
            return {
                user_id: intOrNull(fieldValue(form, "user_id")),
                category_id: intOrNull(fieldValue(form, "category_id")),
                title: fieldValue(form, "title").trim(),
                description: fieldValue(form, "description").trim(),
                body: area ? area.innerHTML : "",
                tag_ids: tagIds
            };
        }
        if (kind === "comment") {
            return {
                user_id: intOrNull(fieldValue(form, "user_id")),
                body: fieldValue(form, "body").trim()
            };
        }
        return {};
    }

    function handleApiForm(form) {
        form.addEventListener("submit", function (event) {
            event.preventDefault();
            clearFormErrors(form);

            var kind = form.getAttribute("data-form-kind");
            var method = (form.getAttribute("data-method") || "POST").toUpperCase();
            var url = form.getAttribute("data-url");
            var payload = buildPayload(form, kind);
            var button = form.querySelector('button[type="submit"]');
            var originalLabel = button ? button.textContent : "";
            if (button) {
                button.disabled = true;
                button.textContent = "Saving...";
            }

            fetch(url, {
                method: method,
                headers: { "Content-Type": "application/json", "Accept": "application/json" },
                body: JSON.stringify(payload)
            }).then(function (response) {
                return parseJson(response).then(function (data) {
                    return { response: response, data: data };
                });
            }).then(function (result) {
                var response = result.response;
                var data = result.data;
                if (!response.ok) {
                    if (button) {
                        button.disabled = false;
                        button.textContent = originalLabel;
                    }
                    showFieldErrors(form, data && data.errors);
                    var hasFieldErrors = data && data.errors && Object.keys(data.errors).length > 0;
                    if (!hasFieldErrors) {
                        showFormError(form, (data && data.message) ? data.message : "Request failed. Please try again.");
                    }
                    return;
                }

                var message = form.getAttribute("data-success-message") || "Saved";
                if (form.getAttribute("data-success-reload") === "true") {
                    reloadFlash(message);
                    return;
                }
                var template = form.getAttribute("data-success-url-template")
                    || form.getAttribute("data-success-url")
                    || "/";
                var target = template;
                if (data && data.id !== undefined && data.id !== null) {
                    target = template.replace("{id}", String(data.id));
                }
                goFlash(target, message);
            }).catch(function () {
                if (button) {
                    button.disabled = false;
                    button.textContent = originalLabel;
                }
                showFormError(form, "Something went wrong. Please check your connection and try again.");
            });
        });
    }

    /* ---------------- Delete confirmation dialog ---------------- */

    function describeDelete(trigger) {
        var type = trigger.getAttribute("data-delete-type") || "item";
        var mode = trigger.getAttribute("data-delete-mode") || "soft";
        var name = trigger.getAttribute("data-delete-name") || "";
        var subject = name ? '"' + name + '" ' : "";

        if (type === "comment") {
            return {
                title: "Delete comment?",
                message: "This comment will be permanently removed. This cannot be undone.",
                confirmLabel: "Delete"
            };
        }
        if (mode === "permanent") {
            if (type === "user") {
                return {
                    title: "Delete user forever?",
                    message: (subject || "This user ") + "will be permanently removed, and their blogs and comments will be removed as well. This cannot be undone.",
                    confirmLabel: "Delete forever"
                };
            }
            return {
                title: "Delete blog forever?",
                message: (subject || "This blog ") + "will be permanently removed together with its comments and tag links. This cannot be undone.",
                confirmLabel: "Delete forever"
            };
        }
        if (type === "user") {
            return {
                title: "Delete user?",
                message: (subject || "This user ") + "will be moved to Trash and can be restored later.",
                confirmLabel: "Delete"
            };
        }
        return {
            title: "Delete blog?",
            message: (subject || "This blog ") + "will be moved to Trash and can be restored later.",
            confirmLabel: "Delete"
        };
    }

    function initDeleteDialog() {
        var dialog = byId("deleteDialog");
        if (!dialog || typeof dialog.showModal !== "function") {
            return;
        }
        var titleEl = dialog.querySelector("[data-dialog-title]");
        var messageEl = dialog.querySelector("[data-dialog-message]");
        var errorEl = dialog.querySelector("[data-dialog-error]");
        var cancelBtn = dialog.querySelector("[data-dialog-cancel]");
        var confirmBtn = dialog.querySelector("[data-dialog-confirm]");
        var activeTrigger = null;

        document.addEventListener("click", function (event) {
            var trigger = event.target.closest("[data-delete-trigger]");
            if (!trigger) {
                return;
            }
            event.preventDefault();
            activeTrigger = trigger;
            var info = describeDelete(trigger);
            titleEl.textContent = info.title;
            messageEl.textContent = info.message;
            confirmBtn.textContent = info.confirmLabel;
            confirmBtn.disabled = false;
            errorEl.hidden = true;
            errorEl.textContent = "";
            if (dialog.open) {
                dialog.close();
            }
            dialog.showModal();
        });

        cancelBtn.addEventListener("click", function () {
            dialog.close();
        });

        dialog.addEventListener("click", function (event) {
            if (event.target === dialog) {
                dialog.close();
            }
        });

        confirmBtn.addEventListener("click", function () {
            if (!activeTrigger) {
                return;
            }
            var url = activeTrigger.getAttribute("data-delete-url");
            var flash = activeTrigger.getAttribute("data-flash") || "Deleted";
            var redirect = activeTrigger.getAttribute("data-redirect");
            confirmBtn.disabled = true;
            errorEl.hidden = true;

            fetch(url, { method: "DELETE", headers: { "Accept": "application/json" } })
                .then(function (response) {
                    if (response.ok) {
                        dialog.close();
                        goFlash(redirect || window.location.href, flash);
                        return null;
                    }
                    return parseJson(response).then(function (data) {
                        throw new Error((data && data.message) ? data.message : "Delete failed. Please try again.");
                    });
                })
                .catch(function (error) {
                    confirmBtn.disabled = false;
                    errorEl.textContent = (error && error.message) ? error.message : "Delete failed. Please try again.";
                    errorEl.hidden = false;
                });
        });
    }

    /* ---------------- Restore buttons (Trash) ---------------- */

    function initRestoreButtons() {
        document.addEventListener("click", function (event) {
            var button = event.target.closest("[data-restore-url]");
            if (!button) {
                return;
            }
            event.preventDefault();
            if (button.disabled) {
                return;
            }
            var url = button.getAttribute("data-restore-url");
            var flash = button.getAttribute("data-flash") || "Restored";
            var target = button.getAttribute("data-restore-target") || window.location.pathname;
            button.disabled = true;

            fetch(url, { method: "POST", headers: { "Accept": "application/json" } })
                .then(function (response) {
                    if (response.ok) {
                        goFlash(target, flash);
                        return null;
                    }
                    return parseJson(response).then(function (data) {
                        throw new Error((data && data.message) ? data.message : "Restore failed. Please try again.");
                    });
                })
                .catch(function (error) {
                    button.disabled = false;
                    window.alert((error && error.message) ? error.message : "Restore failed. Please try again.");
                });
        });
    }

    /* ---------------- Rich text editor ---------------- */

    function escapeHtml(text) {
        return String(text)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;");
    }

    function initEditor() {
        var area = byId("editorArea");
        var toolbar = document.querySelector(".editor-toolbar");
        if (!area || !toolbar) {
            return;
        }
        var savedRange = null;

        function rememberSelection() {
            var sel = window.getSelection();
            if (sel && sel.rangeCount > 0 && area.contains(sel.getRangeAt(0).commonAncestorContainer)) {
                savedRange = sel.getRangeAt(0).cloneRange();
            }
        }

        function restoreSelection() {
            area.focus();
            if (savedRange && area.contains(savedRange.commonAncestorContainer)) {
                var sel = window.getSelection();
                sel.removeAllRanges();
                sel.addRange(savedRange);
            }
        }

        function currentBlock() {
            var sel = window.getSelection();
            if (!sel || sel.rangeCount === 0) {
                return "P";
            }
            var node = sel.getRangeAt(0).startContainer;
            if (node.nodeType === 3) {
                node = node.parentNode;
            }
            while (node && node !== area) {
                if (node.nodeType === 1) {
                    var tag = node.tagName.toUpperCase();
                    if (/^(P|DIV|H1|H2|H3|H4|H5|H6|BLOCKQUOTE|LI|PRE)$/.test(tag)) {
                        return tag;
                    }
                }
                node = node.parentNode;
            }
            return "P";
        }

        area.addEventListener("keyup", rememberSelection);
        area.addEventListener("mouseup", rememberSelection);
        area.addEventListener("input", rememberSelection);
        area.addEventListener("blur", rememberSelection);

        toolbar.addEventListener("mousedown", function (event) {
            event.preventDefault();
        });

        toolbar.addEventListener("click", function (event) {
            var button = event.target.closest("[data-cmd]");
            if (!button) {
                return;
            }
            event.preventDefault();
            var cmd = button.getAttribute("data-cmd");
            restoreSelection();

            if (cmd === "bold" || cmd === "italic" || cmd === "strikeThrough"
                || cmd === "insertUnorderedList" || cmd === "insertOrderedList"
                || cmd === "undo" || cmd === "redo") {
                document.execCommand(cmd, false, null);
            } else if (cmd === "heading") {
                var block = currentBlock();
                var next = block === "H2" ? "H3" : (block === "H3" ? "P" : "H2");
                document.execCommand("formatBlock", false, next);
            } else if (cmd === "quote") {
                document.execCommand("formatBlock", false, currentBlock() === "BLOCKQUOTE" ? "P" : "BLOCKQUOTE");
            } else if (cmd === "link") {
                var sel = window.getSelection();
                var collapsed = !sel || sel.rangeCount === 0 || sel.isCollapsed;
                var url = window.prompt("Link URL", "https://");
                if (url === null) {
                    return;
                }
                url = url.trim();
                if (!url) {
                    return;
                }
                if (!/^(https?:\/\/|mailto:)/i.test(url)) {
                    url = "https://" + url;
                }
                if (collapsed) {
                    document.execCommand("insertHTML", false,
                        '<a href="' + escapeHtml(url) + '">' + escapeHtml(url) + "</a>");
                } else {
                    document.execCommand("createLink", false, url);
                }
            }
            rememberSelection();
        });

        area.addEventListener("paste", function (event) {
            event.preventDefault();
            var clipboard = event.clipboardData || window.clipboardData;
            var text = clipboard ? clipboard.getData("text/plain") : "";
            document.execCommand("insertText", false, text);
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        document.querySelectorAll("form[data-api-form]").forEach(handleApiForm);
        initDeleteDialog();
        initRestoreButtons();
        initEditor();
    });
})();
