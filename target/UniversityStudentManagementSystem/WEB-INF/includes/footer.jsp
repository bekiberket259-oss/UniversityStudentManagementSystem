<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

            <%-- ========== End of page‑specific content ========== --%>
        </main><!-- /#mainContent -->
    </div><!-- /.d-flex (sidebar + main layout) -->

    <!-- ======================== FOOTER ======================== -->
    <footer class="footer-dmu mt-auto">
        <div class="container-fluid">
            <div class="row">
                <div class="col-md-6 text-center text-md-start">
                    <i class="fas fa-university me-1"></i>
                    &copy; <c:out value="${currentYear}" default="2026"/>
                    Debre Markos University ICT Directorate
                </div>
                <div class="col-md-6 text-center text-md-end mt-2 mt-md-0">
                    <small class="opacity-75">
                        <span class="me-3"><i class="fas fa-lock"></i> Secure Connection</span>
                        <span>
                            <i class="fas fa-shield-alt"></i>
                            v<c:out value="${appVersion}" default="1.0.0"/>
                        </span>
                    </small>
                </div>
            </div>
        </div>
    </footer>

    <!-- ======================== SCRIPTS ======================== -->
    <script src="${ctx}/js/jquery.min.js"></script>
    <script src="${ctx}/js/bootstrap.bundle.min.js"></script>
    <script src="${ctx}/js/chart.min.js"></script>
    <script src="${ctx}/js/ux.js"></script>
    <script src="${ctx}/js/main.js"></script>
    <script src="${ctx}/js/mobile.js"></script>
    <!-- Session timeout manager (no inline JavaScript) -->
    <script src="${ctx}/js/session-manager.js"></script>

    <!-- ======================== GLOBAL AJAX LOADER ======================== -->
    <div id="globalLoader" class="mobile-loading d-none"
         role="status" aria-live="assertive" aria-label="Loading content">
        <div>
            <div class="loading-spinner mx-auto mb-2"></div>
            <p class="text-muted small text-center">Loading, please wait…</p>
        </div>
    </div>

    <!-- ======================== SESSION TIMEOUT WARNING TOAST ======================== -->
    <div id="sessionWarningToast" class="toast align-items-center text-bg-warning border-0 position-fixed bottom-0 end-0 m-3"
         role="alert" aria-live="assertive" aria-atomic="true" data-bs-autohide="false">
        <div class="d-flex">
            <div class="toast-body">
                <i class="fas fa-clock me-2"></i>
                Your session will expire in <strong id="sessionCountdown">5:00</strong> minutes.
                <button id="extendSession" class="btn btn-sm btn-outline-dark ms-2">Stay logged in</button>
            </div>
            <button type="button" class="btn-close btn-close-dark me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
    </div>

</body>
</html>