# AGENTS.md

## Cursor Cloud specific instructions

### Overview
SETbang is a Spring MVC 5.0.8 web application (shared office management system) packaged as a WAR and deployed on Apache Tomcat 9. It uses MyBatis with an Oracle Database backend and targets Java 1.8.

### Build
- **JDK**: Use JDK 11 (`JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64`). JDK 21 is installed but incompatible with the old `maven-compiler-plugin` 3.5.1.
- **Build command**: `JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 mvn package -DskipTests`
- WAR output: `target/setbang-1.0.0-BUILD-SNAPSHOT.war`
- The `pom.xml` includes a `<resources>` block to copy mapper XMLs from `src/main/java/mappers/` into the classpath; this is essential because Maven does not copy non-Java files from `src/main/java` by default.

### Run (Tomcat)
- Tomcat 9 is installed at `/opt/tomcat/`.
- Oracle JDBC driver (`ojdbc8.jar`) is placed in `/opt/tomcat/lib/`.
- Deploy: `cp target/setbang-1.0.0-BUILD-SNAPSHOT.war /opt/tomcat/webapps/ROOT.war`
- Start: `JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 /opt/tomcat/bin/catalina.sh run`
- App serves at `http://localhost:8080/`.
- URL pattern uses `*.do` suffix for Spring MVC dispatched requests.

### Database
- The app is hardcoded to connect to Oracle at `jdbc:oracle:thin:@192.168.0.16:1521:orcl` (user `sett`/`bang`). This external Oracle instance is **not available** in Cloud Agent VMs.
- Without the Oracle DB, the application starts and serves static/JSP pages (main page, branch pages, login page), but any DB-dependent feature (login, signup, reservations) will fail with connection errors.
- All MyBatis mapper XMLs use Oracle-specific SQL (`SYSDATE`, `ROWNUM`, sequences, `TO_CHAR`, `DUAL`).

### Tests
- `mvn test` succeeds (no test source files exist in the project).

### Lint
- No separate lint tool is configured; the Maven build runs the compiler with `-Xlint:all`.
