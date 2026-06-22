package com.snapshop.app.core.merchant

object MerchantScriptBuilder {

    private val DEFAULT_PURCHASE_LABELS = listOf(
        "add to cart",
        "add to bag",
        "buy now",
        "buy it now",
        "checkout now",
        "check out now",
        "proceed to checkout",
        "proceed to buy",
        "purchase",
        "order now",
        "shop now",
    )

    fun domReadyScript(): String = """
        (function() {
            if (document.readyState !== 'complete' && document.readyState !== 'interactive') {
                return 'loading';
            }
            var busy = document.querySelector('[aria-busy="true"]');
            if (busy && isVisible(busy)) return 'loading';
            var loaders = document.querySelectorAll(
                '[class*="loading"], [class*="spinner"], [class*="skeleton"], [data-testid*="loading"]'
            );
            for (var i = 0; i < loaders.length; i++) {
                if (isVisible(loaders[i])) return 'loading';
            }
            return 'ready';

            function isVisible(el) {
                if (!el) return false;
                var style = window.getComputedStyle(el);
                if (style.display === 'none' || style.visibility === 'hidden' || parseFloat(style.opacity) === 0) {
                    return false;
                }
                var rect = el.getBoundingClientRect();
                return rect.width > 0 && rect.height > 0;
            }
        })()
    """.trimIndent()

    fun purchaseActionScript(
        selectors: List<String>,
        buttonLabels: List<String> = DEFAULT_PURCHASE_LABELS,
    ): String {
        val selectorsJson = selectors.joinToString(",") { selector ->
            "\"${selector.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        }
        val labelsJson = buttonLabels.joinToString(",") { label ->
            "\"${label.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        }
        return """
            (function() {
                try {
                    function isVisible(el) {
                        if (!el || el.disabled) return false;
                        var style = window.getComputedStyle(el);
                        if (style.display === 'none' || style.visibility === 'hidden' || parseFloat(style.opacity) === 0) {
                            return false;
                        }
                        var rect = el.getBoundingClientRect();
                        return rect.width > 0 && rect.height > 0;
                    }

                    function clickElement(el) {
                        el.dispatchEvent(new MouseEvent('mousedown', { bubbles: true, cancelable: true }));
                        el.dispatchEvent(new MouseEvent('mouseup', { bubbles: true, cancelable: true }));
                        el.click();
                    }

                    function elementLabel(el) {
                        return (
                            (el.innerText || '') + ' ' +
                            (el.value || '') + ' ' +
                            (el.getAttribute('aria-label') || '') + ' ' +
                            (el.getAttribute('title') || '') + ' ' +
                            (el.getAttribute('data-automation-id') || '')
                        ).toLowerCase().trim();
                    }

                    var selectors = [$selectorsJson];
                    for (var i = 0; i < selectors.length; i++) {
                        var el = document.querySelector(selectors[i]);
                        if (isVisible(el)) {
                            clickElement(el);
                            return 'success';
                        }
                    }

                    var labels = [$labelsJson];
                    var candidates = document.querySelectorAll(
                        'button, a, input[type="submit"], input[type="button"], [role="button"]'
                    );
                    for (var t = 0; t < labels.length; t++) {
                        var label = labels[t];
                        for (var c = 0; c < candidates.length; c++) {
                            var candidate = candidates[c];
                            if (!isVisible(candidate)) continue;
                            if (elementLabel(candidate).indexOf(label) !== -1) {
                                clickElement(candidate);
                                return 'success';
                            }
                        }
                    }

                    return 'not_found';
                } catch (e) {
                    return 'error:' + (e.message || 'unknown');
                }
            })()
        """.trimIndent()
    }

    fun clickFirstSelector(selectors: List<String>): String {
        return purchaseActionScript(selectors = selectors, buttonLabels = emptyList())
    }
}
