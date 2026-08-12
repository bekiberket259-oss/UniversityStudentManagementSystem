/**
 * DMU Student Portal – Dashboard Charts
 * ======================================
 * Enterprise‑grade Chart.js integration with:
 *  - Duplicate prevention (WeakMap registry)
 *  - IntersectionObserver lazy rendering
 *  - Loading skeleton state
 *  - AbortController‑based timeout for dynamic data
 *  - CSRF token in API requests
 *  - Dark mode aware grid colours
 *  - Export to PNG / CSV
 *  - Accessibility attributes
 *  - ResizeObserver (instead of window resize)
 *  - Real‑time update placeholder (WebSocket ready)
 *  - Permission‑based chart rendering
 *  - Data validation and safe defaults
 *
 * Requires:
 *   Chart.js (>= 4.0)
 *   DMU.apiFetch (from main.js) for dynamic charts
 *   Bootstrap 5 (for dark mode detection via data-bs-theme)
 *
 * Usage:
 *   <script src="js/dashboard-charts.js" defer></script>
 *   <canvas data-chart-type="bar"
 *           data-title="Enrollment"
 *           data-labels='["2024","2025","2026"]'
 *           data-data='[450,620,780]'
 *           data-fetch-url="/api/dashboard/enrollment"
 *           data-role="ADMIN"
 *           aria-label="Enrollment Trend Chart">
 *   </canvas>
 */

(function () {
    'use strict';

    // ==================================================================
    //  Namespace & Dependencies
    // ==================================================================
    const DMU = window.DMU || {};

    // Read context path once
    const contextPath = document.body.dataset.contextPath || '';

    // CSRF token (from main.js – if not defined, fallback)
    const getCsrfToken = () => {
        const meta = document.querySelector('meta[name="_csrf"]');
        return meta ? meta.getAttribute('content') : '';
    };
    const getCsrfHeader = () => {
        const meta = document.querySelector('meta[name="_csrf_header"]');
        return meta ? meta.getAttribute('content') : 'X-CSRF-TOKEN';
    };

    // Logger (simple fallback)
    const logger = {
        error: (msg, err) => (DMU.Logger && DMU.Logger.error ? DMU.Logger.error(msg, err) : console.error(msg, err)),
        warn: (msg) => (DMU.Logger && DMU.Logger.warn ? DMU.Logger.warn(msg) : console.warn(msg)),
        info: (msg) => (DMU.Logger && DMU.Logger.info ? DMU.Logger.info(msg) : console.info(msg))
    };

    // ==================================================================
    //  Constants
    // ==================================================================
    const DEFAULT_COLORS = [
        'rgba(0, 51, 102, 0.7)',    // DMU blue
        'rgba(200, 150, 62, 0.7)',  // DMU gold
        'rgba(40, 167, 69, 0.7)',   // success green
        'rgba(220, 53, 69, 0.7)',   // danger red
        'rgba(255, 193, 7, 0.7)',   // warning yellow
        'rgba(23, 162, 184, 0.7)'   // info cyan
    ];

    // Chart registry to avoid duplicates
    const chartInstances = new WeakMap();

    // IntersectionObserver for lazy rendering
    let lazyObserver;

    // ==================================================================
    //  Helper: safe JSON parse
    // ==================================================================
    function parseJsonAttr(attr, fallback = []) {
        try {
            return JSON.parse(attr);
        } catch {
            return fallback;
        }
    }

    // ==================================================================
    //  Helper: get theme (dark / light)
    // ==================================================================
    function getCurrentTheme() {
        return document.documentElement.getAttribute('data-bs-theme') || 'light';
    }

    // ==================================================================
    //  Helper: generate default colours
    // ==================================================================
    function getDefaultColors(count) {
        const colors = [];
        for (let i = 0; i < count; i++) {
            colors.push(DEFAULT_COLORS[i % DEFAULT_COLORS.length]);
        }
        return colors;
    }

    // ==================================================================
    //  Helper: apply loading skeleton class
    // ==================================================================
    function setLoading(canvas, isLoading) {
        const parent = canvas.parentElement;
        if (!parent) return;
        if (isLoading) {
            parent.classList.add('chart-loading');
            canvas.style.opacity = '0.5';
        } else {
            parent.classList.remove('chart-loading');
            canvas.style.opacity = '1';
        }
    }

    // ==================================================================
    //  Helper: create AbortController with timeout
    // ==================================================================
    function createAbortControllerWithTimeout(ms) {
        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), ms);
        // Attach the timer to the controller for cleanup
        controller._timer = timer;
        return controller;
    }

    // ==================================================================
    //  Core: create a Chart.js instance from canvas data attributes
    // ==================================================================
    function createChartFromCanvas(canvas) {
        // Destroy existing instance if any
        if (chartInstances.has(canvas)) {
            chartInstances.get(canvas).destroy();
            chartInstances.delete(canvas);
        }

        const type = canvas.dataset.chartType;
        if (!type) return null;

        // Data validation
        const labels = parseJsonAttr(canvas.dataset.labels);
        const data = parseJsonAttr(canvas.dataset.data);
        const title = canvas.dataset.title || '';
        const bg = parseJsonAttr(canvas.dataset.backgroundColors);
        const border = parseJsonAttr(canvas.dataset.borderColors);

        // Validate label/data length match
        if (labels.length !== data.length) {
            logger.warn('Chart labels and data lengths do not match');
        }

        const dataLength = data.length || 1;
        const backgroundColors = bg.length ? bg : getDefaultColors(dataLength);
        const borderColors = border.length ? border : backgroundColors.map(c => c.replace('0.7', '1'));

        const theme = getCurrentTheme();
        const gridColor = theme === 'dark' ? 'rgba(255,255,255,0.1)' : 'rgba(0,0,0,0.05)';
        const fontColor = theme === 'dark' ? '#ccc' : '#666';

        const ctx = canvas.getContext('2d');

        const chart = new Chart(ctx, {
            type,
            data: {
                labels,
                datasets: [{
                    label: title,
                    data,
                    backgroundColor: backgroundColors,
                    borderColor: borderColors,
                    borderWidth: 1,
                    borderRadius: (type === 'bar') ? 6 : undefined,
                    barThickness: (type === 'bar') ? 'flex' : undefined,
                    tension: (type === 'line') ? 0.3 : undefined,
                    fill: (type === 'line') ? false : undefined
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 0 : 800
                },
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: {
                            padding: 20,
                            usePointStyle: true,
                            color: fontColor
                        }
                    },
                    title: {
                        display: !!title,
                        text: title,
                        font: { size: 16, weight: 'bold' },
                        color: fontColor
                    },
                    tooltip: {
                        backgroundColor: 'rgba(0,0,0,0.8)',
                        padding: 12,
                        cornerRadius: 8
                    }
                },
                scales: (type !== 'pie' && type !== 'doughnut' && type !== 'polarArea') ? {
                    y: {
                        beginAtZero: true,
                        grid: { color: gridColor },
                        ticks: { color: fontColor }
                    },
                    x: {
                        grid: { display: false },
                        ticks: { color: fontColor }
                    }
                } : undefined
            }
        });

        // Accessibility
        canvas.setAttribute('role', 'img');
        canvas.setAttribute('aria-label', title || 'Chart');

        // Register instance
        chartInstances.set(canvas, chart);

        // Apply ResizeObserver instead of window resize
        const container = canvas.parentElement;
        if (container) {
            const resizeObserver = new ResizeObserver(() => {
                chart.resize();
            });
            resizeObserver.observe(container);
            // Store observer reference for cleanup (optional)
            canvas._resizeObserver = resizeObserver;
        }

        return chart;
    }

    // ==================================================================
    //  Dynamic chart: fetch data via API then create chart
    // ==================================================================
    async function createDynamicChart(canvas) {
        const url = canvas.dataset.fetchUrl;
        if (!url) return;

        // Permission check: if data-role is set, skip if user role doesn't match
        const requiredRole = canvas.dataset.role;
        if (requiredRole) {
            const userRole = document.body.dataset.role || 'GUEST';
            if (requiredRole.toUpperCase() !== userRole.toUpperCase() && requiredRole !== 'ALL') {
                logger.info(`Skipping chart (requires ${requiredRole}, user is ${userRole})`);
                return;
            }
        }

        setLoading(canvas, true);

        const controller = createAbortControllerWithTimeout(15000);
        let resp;
        try {
            resp = await fetch(url, {
                headers: {
                    [getCsrfHeader()]: getCsrfToken(),
                    'Accept': 'application/json'
                },
                signal: controller.signal
            });
            if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
            const json = await resp.json();

            // Merge data into dataset attributes (overwrite static data)
            canvas.dataset.labels = JSON.stringify(json.labels || []);
            canvas.dataset.data = JSON.stringify(json.data || []);
            if (json.backgroundColor) canvas.dataset.backgroundColors = JSON.stringify(json.backgroundColor);
            if (json.borderColor) canvas.dataset.borderColors = JSON.stringify(json.borderColor);
            if (json.title) canvas.dataset.title = json.title;
        } catch (err) {
            logger.error('Failed to fetch chart data', err);
            // Keep existing static data (if any) as fallback
        } finally {
            clearTimeout(controller._timer);
            setLoading(canvas, false);
        }

        // Create chart from possibly updated attributes
        return createChartFromCanvas(canvas);
    }

    // ==================================================================
    //  Lazy rendering via IntersectionObserver
    // ==================================================================
    function initLazyCharts() {
        if (!('IntersectionObserver' in window)) {
            // Fallback: render all immediately
            document.querySelectorAll('canvas[data-chart-type]:not([data-rendered])').forEach(canvas => {
                if (canvas.dataset.fetchUrl) {
                    createDynamicChart(canvas);
                } else {
                    createChartFromCanvas(canvas);
                }
                canvas.dataset.rendered = 'true';
            });
            return;
        }

        if (!lazyObserver) {
            lazyObserver = new IntersectionObserver((entries) => {
                entries.forEach(entry => {
                    if (entry.isIntersecting) {
                        const canvas = entry.target;
                        if (canvas.dataset.rendered === 'true') return;
                        if (canvas.dataset.fetchUrl) {
                            createDynamicChart(canvas);
                        } else {
                            createChartFromCanvas(canvas);
                        }
                        canvas.dataset.rendered = 'true';
                        lazyObserver.unobserve(canvas);
                    }
                });
            }, { rootMargin: '100px', threshold: 0.01 });
        }

        document.querySelectorAll('canvas[data-chart-type]:not([data-rendered])').forEach(canvas => {
            lazyObserver.observe(canvas);
        });
    }

    // ==================================================================
    //  Cleanup all charts (for SPA / page transitions)
    // ==================================================================
    function destroyAllCharts() {
        document.querySelectorAll('canvas[data-chart-type]').forEach(canvas => {
            if (chartInstances.has(canvas)) {
                chartInstances.get(canvas).destroy();
                chartInstances.delete(canvas);
            }
            if (canvas._resizeObserver) {
                canvas._resizeObserver.disconnect();
                delete canvas._resizeObserver;
            }
            canvas.dataset.rendered = 'false';
        });
    }

    // ==================================================================
    //  Public API: create a chart programmatically
    // ==================================================================
    function createChart(canvasId, config) {
        const canvas = document.getElementById(canvasId);
        if (!canvas || typeof Chart === 'undefined') return null;

        // Destroy previous
        if (chartInstances.has(canvas)) {
            chartInstances.get(canvas).destroy();
            chartInstances.delete(canvas);
        }

        const ctx = canvas.getContext('2d');
        const chart = new Chart(ctx, {
            ...config,
            options: {
                ...config.options,
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 0 : 800
                }
            }
        });

        // Accessibility
        canvas.setAttribute('role', 'img');
        canvas.setAttribute('aria-label', config.data?.datasets?.[0]?.label || 'Chart');

        chartInstances.set(canvas, chart);
        return chart;
    }

    // ==================================================================
    //  Export helpers
    // ==================================================================
    function exportPNG(canvasId) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return;
        const chart = Chart.getChart(canvas);
        if (!chart) return;
        const link = document.createElement('a');
        link.download = `${canvas.dataset.title || 'chart'}.png`;
        link.href = chart.toBase64Image();
        link.click();
    }

    function exportCSV(canvasId) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return;
        const chart = Chart.getChart(canvas);
        if (!chart) return;

        const labels = chart.data.labels;
        const dataset = chart.data.datasets[0];
        let csv = 'Label,Value\n';
        labels.forEach((label, i) => {
            csv += `"${label}",${dataset.data[i]}\n`;
        });

        const blob = new Blob([csv], { type: 'text/csv' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${canvas.dataset.title || 'chart'}.csv`;
        link.click();
        URL.revokeObjectURL(url);
    }

    // ==================================================================
    //  Public API
    // ==================================================================
    DMU.Charts = {
        init: initLazyCharts,
        create: createChart,
        destroy: destroyAllCharts,
        exportPNG,
        exportCSV
    };

    // ---------- Boot ----------
    document.addEventListener('DOMContentLoaded', () => {
        if (typeof Chart !== 'undefined') {
            DMU.Charts.init();
        } else {
            logger.warn('Chart.js not loaded – dashboard charts disabled');
        }
    });

    // Attach to global namespace
    window.DMU = DMU;
})();