/**
 * DMU Student Portal – Mobile Experience Script
 * ==============================================
 * Enterprise‑grade enhancements for touch and mobile devices:
 *  - Touch‑device detection (adds `touch-device` / `no-touch` class to `<html>`)
 *  - Responsive navbar: auto‑close on navigation click
 *  - Scrollable table indicators (CSS shadow classes)
 *  - Lazy‑loading images via IntersectionObserver
 *  - Pull‑to‑refresh on main content (with configurable threshold)
 *  - Resize / orientation debounced handler (re‑evaluates table shadows)
 *  - Disabled sticky hover after tap (no‑hover class)
 *  - Passive scroll/touch/wheel listeners for performance
 *  - Network status detection (online/offline banner)
 *  - Safe‑area inset handling (notched phones)
 *  - Double‑tap zoom prevention on interactive elements
 *  - Reduced‑motion awareness (OS preference)
 *  - Context path dynamically read from <body data‑context‑path>
 *
 * Usage:
 *   <script src="js/mobile.js" defer></script>
 *   <html lang="en" class="no-js"> … </html>
 *   <body data-context-path="${pageContext.request.contextPath}">
 */

(function () {
    'use strict';

    // ---------- Shortcuts ----------
    const $ = (sel, ctx = document) => ctx.querySelector(sel);
    const $$ = (sel, ctx = document) => [...ctx.querySelectorAll(sel)];

    // ---------- Context ----------
    const contextPath = document.body.dataset.contextPath || '';

    // ---------- Namespace ----------
    const DMU = window.DMU || {};

    // ==================================================================
    //  TOUCH DEVICE DETECTION
    // ==================================================================
    function detectTouch() {
        const isTouch = ('ontouchstart' in window) ||
                        (navigator.maxTouchPoints > 0) ||
                        (navigator.msMaxTouchPoints > 0);
        const html = document.documentElement;
        if (isTouch) {
            html.classList.add('touch-device');
            html.classList.remove('no-touch');
        } else {
            html.classList.add('no-touch');
            html.classList.remove('touch-device');
        }
    }

    // ==================================================================
    //  RESPONSIVE NAVBAR
    // ==================================================================
    function initNavbar() {
        const navbarCollapse = $('.navbar-collapse');
        if (!navbarCollapse) return;

        // Close the mobile menu when a navigation link is tapped
        $$('.navbar-nav .nav-link', navbarCollapse).forEach((link) => {
            link.addEventListener('click', () => {
                const bsCollapse = bootstrap.Collapse.getInstance(navbarCollapse);
                if (bsCollapse) bsCollapse.hide();
            });
        });
    }

    // ==================================================================
    //  SCROLLABLE TABLE INDICATORS (shadow classes)
    // ==================================================================
    function initScrollableTables() {
        $$('.table-responsive').forEach((wrapper) => {
            const update = () => {
                const hasLeft = wrapper.scrollLeft > 5;
                const hasRight = wrapper.scrollLeft + wrapper.clientWidth < wrapper.scrollWidth - 5;
                wrapper.classList.toggle('table-scroll-start', hasLeft);
                wrapper.classList.toggle('table-scroll-end', hasRight);
            };

            wrapper.addEventListener('scroll', update, { passive: true });
            update();  // initial state

            // Re‑evaluate on window resize (debounced below)
            window.addEventListener('resize', update, { passive: true });
        });
    }

    // ==================================================================
    //  LAZY LOADING IMAGES (IntersectionObserver)
    // ==================================================================
    function initLazyImages() {
        const images = $$('img[data-src]');
        if (!images.length) return;

        if (!('IntersectionObserver' in window)) {
            // Fallback: load all immediately
            images.forEach(img => { img.src = img.dataset.src; img.removeAttribute('data-src'); });
            return;
        }

        const observer = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    const img = entry.target;
                    img.src = img.dataset.src;
                    img.removeAttribute('data-src');
                    observer.unobserve(img);
                }
            });
        }, { rootMargin: '200px 0px', threshold: 0.01 });

        images.forEach(img => observer.observe(img));
    }

    // ==================================================================
    //  PULL‑TO‑REFRESH
    // ==================================================================
    function initPullToRefresh() {
        const container = $('.main-content') || document.body;
        let startY = 0;
        let pulling = false;
        const threshold = 80;   // px pull distance to trigger refresh

        container.addEventListener('touchstart', (e) => {
            if (container.scrollTop <= 5) {
                startY = e.touches[0].pageY;
                pulling = true;
            }
        }, { passive: true });

        container.addEventListener('touchmove', (e) => {
            if (!pulling) return;
            const distance = e.touches[0].pageY - startY;
            if (distance > threshold) {
                container.classList.add('pull-refresh-active');
            } else {
                container.classList.remove('pull-refresh-active');
            }
        }, { passive: true });

        container.addEventListener('touchend', () => {
            if (container.classList.contains('pull-refresh-active')) {
                container.classList.remove('pull-refresh-active');
                // Optionally, you could reload or call a custom function
                location.reload();
            }
            pulling = false;
        }, { passive: true });
    }

    // ==================================================================
    //  RESIZE / ORIENTATION DEBOUNCE
    // ==================================================================
    let resizeTimer;
    window.addEventListener('resize', () => {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(() => {
            // Trigger a scroll event on table wrappers to update shadows
            $$('.table-responsive').forEach(w => w.dispatchEvent(new Event('scroll')));
            // Additional responsive logic could be added here (e.g., adjust chart sizes)
        }, 300);
    }, { passive: true });

    // ==================================================================
    //  DISABLE STICKY HOVER ON TOUCH (prevents tap‑and‑hold ghost)
    // ==================================================================
    function disableTouchHover() {
        document.addEventListener('touchstart', () => {
            document.documentElement.classList.add('no-hover');
        }, { passive: true });

        document.addEventListener('touchend', () => {
            setTimeout(() => {
                document.documentElement.classList.remove('no-hover');
            }, 100);
        });
    }

    // ==================================================================
    //  NETWORK STATUS DETECTION
    // ==================================================================
    function initNetworkStatus() {
        const statusBar = document.createElement('div');
        statusBar.id = 'networkStatus';
        statusBar.className = 'd-none position-fixed top-0 start-0 w-100 text-center py-1 bg-warning text-dark';
        statusBar.setAttribute('role', 'alert');
        statusBar.textContent = 'You are offline. Some features may be unavailable.';
        document.body.insertBefore(statusBar, document.body.firstChild);

        const update = () => {
            if (!navigator.onLine) {
                statusBar.classList.remove('d-none');
            } else {
                statusBar.classList.add('d-none');
            }
        };

        window.addEventListener('online', update);
        window.addEventListener('offline', update);
        update();
    }

    // ==================================================================
    //  SAFE‑AREA HANDLING (for notched phones)
    // ==================================================================
    function applySafeArea() {
        const meta = document.createElement('meta');
        meta.name = 'viewport';
        meta.content = 'width=device-width, initial-scale=1.0, viewport-fit=cover';
        // Only add if not already present with similar content
        if (!$('meta[name="viewport"]')) {
            document.head.appendChild(meta);
        }

        // Add CSS custom property for safe area padding (can be used in stylesheets)
        document.documentElement.style.setProperty('--safe-area-inset-top', 'env(safe-area-inset-top)');
        document.documentElement.style.setProperty('--safe-area-inset-bottom', 'env(safe-area-inset-bottom)');
    }

    // ==================================================================
    //  DOUBLE‑TAP ZOOM PREVENTION (on interactive elements)
    // ==================================================================
    function preventDoubleTapZoom() {
        // Prevent double‑tap zoom on buttons and links (but not on text fields)
        document.addEventListener('touchstart', (e) => {
            if (e.touches.length > 1) return; // multi‑touch allowed
            const target = e.target.closest('button, a, [role="button"]');
            if (target) {
                e.preventDefault();
                target.click();
            }
        }, { passive: false });
    }

    // ==================================================================
    //  REDUCED‑MOTION AWARENESS
    // ==================================================================
    function respectReducedMotion() {
        const mq = window.matchMedia('(prefers-reduced-motion: reduce)');
        if (mq.matches) {
            document.documentElement.classList.add('reduced-motion');
        }
        mq.addEventListener('change', (e) => {
            document.documentElement.classList.toggle('reduced-motion', e.matches);
        });
    }

    // ==================================================================
    //  PASSIVE LISTENERS (global performance optimization)
    // ==================================================================
    function applyPassiveListeners() {
        // Ensure wheel events are passive (improves scroll performance)
        document.addEventListener('wheel', () => {}, { passive: true });
        document.addEventListener('mousewheel', () => {}, { passive: true });
    }

    // ==================================================================
    //  INITIALISATION (modular, called on DOMContentLoaded)
    // ==================================================================
    DMU.Mobile = {
        init() {
            detectTouch();
            initNavbar();
            initScrollableTables();
            initLazyImages();
            initPullToRefresh();
            disableTouchHover();
            initNetworkStatus();
            applySafeArea();
            preventDoubleTapZoom();
            respectReducedMotion();
            applyPassiveListeners();
        }
    };

    // ---------- Boot ----------
    document.addEventListener('DOMContentLoaded', () => DMU.Mobile.init());

    // Expose globally
    window.DMU = DMU;
})();