---
name: WebView session isolation
description: The Android quad-browser layout must use WebView multi-profile support for same-process session isolation.
---

`WebView.setDataDirectorySuffix()` is process-wide and can only be assigned once per process, so it cannot isolate four WebViews inside one Activity. Separate `android:process` values cannot place child Views into one Activity hierarchy. For a 2x2 layout, use AndroidX WebKit `MULTI_PROFILE`, assign one named profile per WebView, and fail explicitly when the installed WebView provider lacks that feature instead of silently sharing sessions.

**Why:** The requested UI requires four simultaneous native Views in one window, while the legacy suffix API isolates processes rather than individual Views.

**How to apply:** When changing this app's session setup, preserve one persistent named profile per quadrant and keep the unsupported-provider message.