<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="en">
  <head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="theme-color" content="#0f172a">
    <title>Hotel UiTM | Book2Me</title>
    <link rel="stylesheet" href="${contextPath}/assets/css/portal.css">
    <script src="${contextPath}/assets/js/app.js?v=payment-6" defer></script>
  </head>
  <body class="bg-slate-50 text-slate-800">
    <div id="book2me-app" data-screen="landing" data-context-path="${contextPath}">
      <jsp:include page="/WEB-INF/views/landing.jsp" />
      <jsp:include page="/WEB-INF/views/auth.jsp" />
      <jsp:include page="/WEB-INF/views/customer.jsp" />
      <jsp:include page="/WEB-INF/views/staff.jsp" />
      <jsp:include page="/WEB-INF/views/admin.jsp" />
      <div data-session-expired class="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-[9999] flex items-center justify-center p-4 hidden">
        <div class="bg-white rounded-2xl max-w-sm w-full p-6 text-center space-y-4 border border-slate-100 shadow-2xl">
          <div class="w-12 h-12 bg-amber-50 rounded-full flex items-center justify-center mx-auto text-amber-600">
            <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <circle cx="12" cy="12" r="10"></circle><path d="M12 6v6l4 2"></path>
            </svg>
          </div>
          <div class="space-y-2">
            <h3 class="text-lg font-bold text-slate-900">Session Expired</h3>
            <p class="text-xs text-slate-500 leading-relaxed">You have been logged out automatically due to 5 minutes of inactivity. Please sign in again.</p>
          </div>
          <button type="button" data-action="acknowledge-session-expired" class="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-semibold cursor-pointer transition shadow-sm">Acknowledge</button>
        </div>
      </div>
    </div>
  </body>
</html>
