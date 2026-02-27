# AGENTS.md

## Cursor Cloud specific instructions

### Project Overview

SETbang is a Spring MVC 5.0.8 shared office management web application (WAR deployment). It uses MyBatis for ORM, JSP views with Bootstrap 5/jQuery, and targets JDK 8.

### Build & Run

- **Build**: `JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64 mvn clean compile -DskipTests` (JDK 8 is required; JDK 21 fails due to Lombok 1.18.4 module access issues)
- **Package**: After compilation, copy MyBatis mapper XMLs before packaging:
  ```
  mkdir -p target/classes/mappers && cp src/main/java/mappers/*.xml target/classes/mappers/
  mvn war:war -DskipTests
  ```
- **Deploy**: Copy the WAR to Tomcat: `cp target/setbang-1.0.0-BUILD-SNAPSHOT.war /opt/tomcat/webapps/setbang.war`
- **Start Tomcat**: `JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64 /opt/tomcat/bin/startup.sh`
- **Stop Tomcat**: `JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64 /opt/tomcat/bin/shutdown.sh`
- **App URL**: http://localhost:8080/setbang/

### Key Gotchas

1. **JDK 8 required**: The project uses Lombok 1.18.4 which is incompatible with JDK 11+. Always set `JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64`.
2. **Mapper XMLs not auto-copied**: MyBatis mapper XMLs live in `src/main/java/mappers/` (an Eclipse convention). Maven does not copy non-Java files from source directories by default. You must manually copy them to `target/classes/mappers/` after `mvn compile` and before `mvn war:war`.
3. **Stale class files**: The repository contains a pre-compiled `HomeController.class` in `target/` that conflicts with `IndexController`. Always run `mvn clean` before building.
4. **Oracle DB**: The app is configured to connect to Oracle at `192.168.0.16:1521` (user `sett`/password `bang`). The Oracle JDBC driver (`ojdbc8.jar`) must be in Tomcat's `lib/` directory. Without Oracle DB, static pages (main, branch info, login) still render, but DB-dependent features (booking, member management, etc.) will fail.
5. **No automated tests**: The project has no test source files in `src/test/`.
6. **Servlet mapping**: Only `*.do` URLs route through Spring DispatcherServlet. The root `index.jsp` is served directly by Tomcat.

### Lint

No dedicated lint tool is configured. Maven compiler warnings (`-Xlint:all`) serve as the primary code quality check during `mvn compile`.

### System Dependencies

- JDK 8 (`openjdk-8-jdk`)
- Maven 3.x
- Apache Tomcat 9 (installed at `/opt/tomcat`)
- Oracle JDBC driver (`ojdbc8.jar` in `/opt/tomcat/lib/`)
