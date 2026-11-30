# Repository Guidelines

## Project Structure & Module Organization

This is a Java 17 Maven project. Production code lives under `src/main/java/com/mailserver/`: `server/` contains the mail protocol servers and handlers, `client/` contains Swing interfaces and protocol clients, `dao/` and `database/` handle MySQL access, and `model/` contains mail and user data types. `Main.java` starts the servers; `ServerConfig.java` defines protocol ports. Maven output goes to the ignored `target/` directory. There are currently no committed test sources or asset directories.

## Build, Test, and Development Commands

Run commands from the repository root with JDK 17 and Maven installed:

- `mvn clean package` compiles the project and creates a JAR in `target/`.
- `mvn test` runs Maven's test phase; currently it finds no automated tests.
- `mvn exec:java -Dexec.mainClass=com.mailserver.Main` starts the mail servers.
- `mvn exec:java -Dexec.mainClass=com.mailserver.client.MailClientGUI` opens the Swing client. Start the server first.

The `.bat` and `.sh` launchers contain fixed paths to their original development machines. Update those paths for your checkout or use the Maven commands above.

## Coding Style & Naming Conventions

Follow the existing Java layout: four-space indentation, braces on the declaration line, and one public class per matching `.java` file. Use `UpperCamelCase` for classes, `lowerCamelCase` for methods and fields, and `UPPER_SNAKE_CASE` for constants. Keep package names lowercase under `com.mailserver`. Place protocol logic in `server/`, persistence in `dao/`, and UI code in `client/`. No formatter or linter is configured; keep changes consistent with neighboring files.

## Testing Guidelines

There is no testing framework or coverage threshold yet. For new automated tests, use Maven's standard `src/test/java` tree, mirror the production package, and name classes `*Test`. Add the required test dependency to `pom.xml`. For protocol changes, manually exercise the relevant SMTP, POP3, or IMAP client against a running server and record the commands and result in the pull request.

## Configuration & Security

The application expects a local MySQL `mail_server` database; connection settings appear in `DatabaseConnection.java` and `ServerGUI.java`. Configure local credentials before running, and never commit real passwords, database dumps, or generated logs. Check `ServerConfig.java` for the listening ports before starting another instance.

## Commits & Pull Requests

Recent commits use short, descriptive subjects, but no strict convention is established. Write an imperative subject that names the change, such as `Fix POP3 message retrieval`. In pull requests, explain the behavior changed, list build and manual test results, link a relevant issue when one exists, and include screenshots for Swing UI changes.
