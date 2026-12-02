# Book2Me JSP Frontend

This is a separate Java 21 Maven WAR project. It uses JSP/JSTL for the page views, Java servlets for the portal entry point and API proxy, and the original compiled CSS and image assets. It does not modify the existing backend or React project.

## Requirements

- Java 21
- Maven 3.9+
- Apache Tomcat 10.1
- The existing Book2Me Java API running at `http://127.0.0.1:5000`

JSP requires a servlet container. Tomcat 10.1 is used because it supports Jakarta Servlet 6.0 and JSP 3.1 and is supported by both NetBeans and VS Code.

## Configure the API

The default API address is in `src/main/resources/application.properties`:

```properties
backend.url=http://127.0.0.1:5000
```

Override it with the `BOOK2ME_BACKEND_URL` environment variable or the JVM property `-Dbook2me.backend.url=...`. Browser requests to `/api/*` go through `ApiProxyServlet`; the existing API and its database configuration remain unchanged.

## Run in VS Code

1. Install Java 21, Maven, and the VS Code Extension Pack for Java.
2. Install Tomcat 10.1 and set `CATALINA_HOME` to its installation folder.
3. Start the existing Book2Me backend and confirm it is available on port 5000.
4. Open this `jsp-frontend` folder in VS Code.
5. In the integrated terminal, run:

   ```powershell
   mvn clean package
   ```

6. Copy `target\book2me-jsp-frontend.war` to `%CATALINA_HOME%\webapps\` and start Tomcat with `%CATALINA_HOME%\bin\startup.bat`.
7. Open `http://localhost:8080/book2me-jsp-frontend/`.

To use a different backend address when starting Tomcat, set `BOOK2ME_BACKEND_URL` before starting it.

## Run in NetBeans

1. Install Java 21, Maven, and Apache Tomcat 10.1.
2. In NetBeans, use **File > Open Project** and select this `jsp-frontend` folder.
3. Add Tomcat in **Tools > Servers** if it is not already configured.
4. Start the existing Book2Me backend on port 5000.
5. Right-click the project and choose **Run**. If the WAR is not deployed automatically, use **Clean and Build**, then deploy `target\book2me-jsp-frontend.war` to Tomcat.
6. Open `http://localhost:8080/book2me-jsp-frontend/`.

## React-to-JSP mapping

| Original React source | JSP frontend |
| --- | --- |
| `frontend/src/App.tsx` | `PortalServlet.java`, `WEB-INF/views/portal.jsp`, `assets/js/app.js` |
| `frontend/src/components/LandingPage.tsx` | `WEB-INF/views/landing.jsp`, `assets/js/app.js` |
| `frontend/src/components/AuthScreen.tsx` | `WEB-INF/views/auth.jsp`, `assets/js/app.js` |
| `frontend/src/components/CustomerDashboard.tsx` | `WEB-INF/views/customer.jsp`, `assets/js/app.js` |
| `frontend/src/components/StaffDashboard.tsx` | `WEB-INF/views/staff.jsp`, `assets/js/app.js` |
| `frontend/src/components/AdminDashboard.tsx` | `WEB-INF/views/admin.jsp`, `assets/js/app.js` |
| `frontend/src/components/CustomDatePicker.tsx` | Date-picker markup in the JSP views and date-picker behavior in `assets/js/app.js` |
| `frontend/src/index.css` and `frontend/dist/assets/index-C0vwQ1K9.css` | `assets/css/portal.css` (compiled CSS copied unchanged) |
| `frontend/src/assets/Logo.png` and `frontend/src/assets/roomhalls/*` | `assets/images/` and `assets/roomhalls/` |
| Existing `/api/*` calls | `ApiProxyServlet.java` and `BackendApiClient.java` |

`index.jsp` forwards the root URL to `PortalServlet`. The portal JSP includes all five screen views; the browser controller switches screens without changing the displayed URL, matching the original app's single-page navigation model. API responses populate the dashboard views and all API requests are forwarded to the existing Java backend.

## Known differences

- React hooks and component state have been translated to DOM event handling in `assets/js/app.js`. The same screens, forms, and API routes are retained, but React's render lifecycle is not present.
- React `motion` transitions and some Lucide icon components are represented by static markup in the Java-rendered view templates; those details are not guaranteed to be pixel-identical.
- A live browser comparison against every React state and form was not completed as part of this source conversion. Confirm the React and JSP views side by side before treating the result as pixel-perfect.
- `ApiProxyServlet` requires the existing API to be running. When it is unavailable, the proxy returns an HTTP 502 JSON error rather than rendering mock data.

