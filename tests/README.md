# Automated tests

Say here how to run each suite, from a fresh clone, one command per suite. The Portal's unit and integration
tests live in `portal/src/test` and run with `cd portal` and `./mvnw test` (Windows: `.\mvnw.cmd test`). Suggested
folders for the other suites:

| Folder | Suite |
| --- | --- |
| `tests/api/` | Engine API tests (black-box) |
| `tests/e2e/` | End-to-end tests (for example Playwright) |
| `tests/performance/` | Performance scripts and results (JMeter `.jmx` or k6) |
| `tests/ai-eval/` | AI Assistant evaluation scripts and raw outputs |

Every test names the requirement and the designed test case it implements.

## Integration tests

Portal to Engine, service layer to database (Spring context) and web layer to security (MockMvc). The classes end
in `IntegrationTest` and are in `portal/src/test/java`. Use JDK 17 or 21. Nothing has to be started first: the
Engine is replaced by WireMock. A test that exposes an open defect fails.

From a fresh clone (macOS / Linux / Git Bash):

```bash
cd portal && ./mvnw test "-Dtest=*IntegrationTest" -Dmaven.test.failure.ignore=true
```

Windows PowerShell:

```powershell
cd portal; .\mvnw.cmd test "-Dtest=*IntegrationTest" "-Dmaven.test.failure.ignore=true"
```

With a newer JDK (for example JDK 27), JaCoCo and Mockito do not work as configured. Add
`"-Djacoco.skip=true" "-DargLine=-Dnet.bytebuddy.experimental=true"` (no coverage report is written).

The fault injection tests include two 10 second read timeouts, so the run waits for them. Results are in
`portal/target/surefire-reports`.
