# Test strategy

Presented at M1 and kept up to date. The structure is yours; it must at least cover the points below.

# UniPlace – Test Strategy

**Course:** INFS4202 – Software Testing & Quality Assurance  
**Project:** UniPlace  
**Version:** 1.0  
**Status:** Draft – update throughout the project 
**Testing target:** UniPlace Portal and Matching & Compliance Engine

---

## 1. Introduction

### 1.1 Purpose

This document defines the testing strategy for the UniPlace system. It explains how the team will identify, design, execute, and report tests to discover defects and evaluate whether the system meets its specified requirements.

The strategy covers the selected functional modules, non-functional requirements, testing levels, techniques, tools, team responsibilities, and defect-management process.

### 1.2 Testing objectives

The main objectives are to:

- Identify defects that prevent the system from meeting its specified requirements.
- Verify the correctness of the Users and Access (USR), Postings (POS), and Applications (APP) modules.
- Evaluate the integration between the Portal and the Matching & Compliance Engine.
- Test the Engine independently through its API.
- Assess non-functional characteristics such as performance, security, and reliability.
- Automate tests at multiple testing levels.
- Record reproducible defects in GitHub Issues.
- Maintain traceability between requirements, test cases, test results, and reported defects.

## 2. System overview

UniPlace consists of the following main components:

### 2.1 Portal

The Portal is the main application through which Students, Recruiters, and Coordinators interact with the system.

It manages:
- User authentication and authorisation.
- Student and company information.
- Internship postings.
- Applications and their statuses.
- Business rules and database operations.
- Communication with external services.

The Portal is the primary white-box testing target because its source code is available.

### 2.2 Matching & Compliance Engine

The Engine is a separate Java application that communicates with the Portal through REST API requests.

It performs operations such as:
- Eligibility checks.
- Candidate matching.
- Candidate ranking.
- Interview-slot validation.
- Allowance calculations.

The Engine is the primary black-box testing target because its source code is not provided. Its behaviour will be evaluated using the supplied OpenAPI contract and API responses.

### 2.3 AI Assistant

The AI Assistant provides functionality such as motivation-letter feedback and interview-question generation.

Testing will examine its functional behaviour, reliability, security, and handling of invalid or malicious input.

## 3. Testing scope

### 3.1 In-scope modules

The team has selected three primary functional modules.

| Module | Description | Main testing focus |
|---|---|---|
| USR – Users and Access | User accounts, login, sessions, and permissions | Authentication, account locking, session expiration, and role-based access |
| POS – Postings | Internship posting creation and management | Posting validation, deadlines, available seats, and company ownership |
| APP – Applications | Student applications and recruiter decisions | Application submission, duplicate prevention, status transitions, shortlisting, and withdrawal |

### 3.2 Non-functional testing

Non-functional testing will examine requirements relating to:

- Performance and response times.
- Concurrent user activity.
- Security and access control.
- Reliability and error handling.
- Data persistence and recovery.
- AI Assistant security and reliability.

### 3.3 Out-of-scope areas

The team will prioritise the three selected modules and their related requirements. Other functional areas may be examined where they affect these modules or their integration.

Any additional testing outside the selected scope will be documented separately.

## 4. Risk assessment

Testing priorities will be determined by the potential impact and likelihood of defects.

| Risk area | Potential impact | Testing priority |
|---|---|---|
| Authentication and authorisation | Unauthorised users may access protected information | High |
| Session management | Sessions may remain active longer than permitted | High |
| Posting validation | Invalid postings may be published | High |
| Application processing | Applications may be duplicated or processed incorrectly | High |
| Application status transitions | Applications may enter invalid states | High |
| Portal–Engine communication | Incorrect or unavailable Engine responses may affect Portal functionality | High |
| Performance | Slow responses or failures under concurrent usage | Medium–High |
| AI Assistant | Prompt injection or incorrect handling of provider failures | Medium–High |

High-priority areas will receive additional testing attention, including boundary cases, invalid inputs, and negative scenarios.

## 5. Testing levels

The team will use multiple testing levels to evaluate individual components and the complete application.

### 5.1 Unit testing

Unit testing examines individual methods or components in isolation.

It will primarily be used to test Portal business logic, including:
- Login failure handling.
- Session expiration calculations.
- Role and ownership validation.
- Posting validation.
- Application status transitions.
- Application eligibility rules.

**Tools:** JUnit 5 and Mockito.

### 5.2 Integration testing

Integration testing examines whether different components work correctly together.

Testing will include:
- Portal services communicating with repositories.
- Portal workflows involving multiple services.
- Portal communication with the Engine.
- Handling Engine errors and unavailable responses.
- Application processing involving related system components.

### 5.3 API testing

API testing will evaluate the Engine independently through its REST endpoints.

The supplied `engine/openapi.yaml` file will be treated as the authoritative API contract.

Testing will examine:
- Valid requests and responses.
- Invalid or incomplete input.
- Boundary values.
- HTTP status codes.
- Response structures.
- Error handling.

**Tools:** Postman and curl.

### 5.4 System testing

System testing will evaluate complete user workflows through the running application.

Examples include:
- Logging in using different roles.
- Creating and publishing internship postings.
- Submitting applications.
- Processing application decisions.
- Attempting unauthorised access.
- Evaluating performance under concurrent usage.

## 6. Testing techniques

The team will use both white-box and black-box testing techniques.

### 6.1 White-box testing

White-box testing examines the internal implementation and code structure.

It will primarily be applied to the Portal because its source code is available.

Techniques include:
- Statement and branch coverage.
- Boundary-value analysis.
- Condition testing.
- State-transition testing.
- Exception and error-path testing.

### 6.2 Black-box testing

Black-box testing evaluates system behaviour without relying on internal implementation details.

It will primarily be applied to the Engine API and complete Portal workflows.

Techniques include:
- Equivalence partitioning.
- Boundary-value analysis.
- Decision-table testing.
- State-transition testing.
- Negative testing.
- Input validation testing.

### 6.3 Technique selection

The technique will be selected according to the requirement being tested.

For example, account locking after five failed login attempts is suitable for boundary-value testing, while application status changes are suitable for state-transition testing.

## 7. Test environment and tools

Testing will be performed locally using the supplied UniPlace project environment.

| Component | Tool / technology |
|---|---|
| Programming language | Java 17 |
| Application framework | Spring Boot 3 |
| Unit testing | JUnit 5 |
| Mocking | Mockito |
| Build and execution | Maven Wrapper |
| Code coverage | JaCoCo |
| API testing | Postman / curl |
| Browser testing | Chrome / Firefox |
| Version control | Git |
| Repository and issue tracking | GitHub |
| AI evaluation | Simulated provider or configured AI provider |

### 7.1 Application environment

- Portal: `http://127.0.0.1:8080`
- Engine: `http://127.0.0.1:8081`
- Engine health endpoint: `/api/v1/health`

### 7.2 Test execution commands

Portal tests will be executed from the `portal` directory.

Windows:

```bash
mvnw.cmd test
```

macOS / Linux:

```bash
./mvnw test
```

The team will review the test execution reports and JaCoCo coverage reports generated by the project.

## 8. Team roles and responsibilities

The team will divide responsibilities to ensure that test design, implementation, execution, and defect reporting are distributed.

| Role | Responsibility | Assigned member |
|---|---|---|
| Test lead | Maintain the strategy, coordinate testing activities, and monitor progress | To be assigned |
| Portal test owner | Design and implement Portal tests | To be assigned |
| Engine / integration test owner | Perform Engine API and integration testing | To be assigned |
| All members | Review test cases, execute tests, reproduce defects, and maintain evidence | All team members |

Each member must maintain a record of their contributions through Git commits, test cases, and reported issues.

## 9. Git workflow and collaboration

GitHub will be used for version control, collaboration, and defect tracking.

The team will follow these practices:

1. Maintain the original vendor import as the project baseline.
2. Create branches for individual testing tasks or changes.
3. Use descriptive commit messages.
4. Review changes before merging them into the main branch.
5. Track defects using GitHub Issues.
6. Use GitHub Actions to execute the available test workflow on pushes.
7. Keep API keys and the `portal/data` directory out of the repository.
8. Maintain the final project version using the required `final` repository tag.

## 10. Defect management

Any suspected defect must be reproduced before it is reported.

Defects will be documented through GitHub Issues using the supplied defect-report template.

Each report should contain:

- Defect title and description.
- Related requirement ID.
- Steps to reproduce.
- Expected result.
- Actual result.
- Severity and priority.
- Supporting evidence.
- Defect category.
- Assigned team member.

Defects will be categorised according to their impact and assigned an appropriate severity and priority.

The team will also investigate whether multiple failures share a common root cause.

## 11. AI-assisted testing and AI Assistant evaluation

AI tools may be used to support test design, test-data generation, code understanding, and documentation.

However, generated outputs must be reviewed and verified against the project requirements and actual system behaviour.

Every meaningful AI-assisted artefact retained by the team must be recorded in:

`docs/ai-usage-log.md`

The AI Assistant itself will be tested for:
- Correct motivation-letter feedback.
- Appropriate interview-question generation.
- Protection against prompt injection.
- Proper handling of invalid responses.
- Provider timeout and failure handling.
- Consistency of repeated evaluations.
- Protection of sensitive information and secrets.

Where repeated experiments are performed, the team will record the provider, model, test input, and observed results.

## 12. Test execution and reporting

Testing will be performed progressively throughout the project.

The general execution process will be:

1. Review the relevant requirements.
2. Design test cases and identify expected results.
3. Review test cases against the requirements.
4. Prepare the required test data and environment.
5. Execute automated and manual tests.
6. Record actual results and execution status.
7. Reproduce suspected defects.
8. Create GitHub Issues for confirmed defects.
9. Re-run relevant tests after changes.
10. Update test documentation and report the results.

Test cases will be maintained in `docs/test-cases.md` or the team's test-case spreadsheet.

Each test case must be traceable to at least one requirement ID.

Execution results must distinguish between **Not Run, Pass, Fail, and Blocked**. A test must not be marked as passed unless its actual result satisfies the expected result.

## 13. Entry and exit criteria

### 13.1 Entry criteria

Testing may begin when:
- The relevant requirements have been reviewed.
- The application and required dependencies are available.
- The test environment is configured.
- Required test data and accounts are available.
- Test cases have been designed and reviewed.

### 13.2 Exit criteria

Testing will be considered complete when:
- The planned test cases have been executed or their blocked status has been explained.
- Actual results have been recorded.
- Automated testing is demonstrated at two or more testing levels.
- Engine API testing has been performed.
- Relevant test evidence has been collected.
- Reproducible defects have been documented in GitHub Issues.
- Remaining risks and untested areas have been identified.
- The test results are ready to be included in the final report.

## 14. Strategy review and updates

This strategy will be reviewed throughout the project.

Changes may be required when:
- New defects reveal additional areas of risk.
- Test execution identifies gaps in coverage.
- Requirements are clarified.
- Testing tools or environments change.
- The team receives feedback from the instructor.

Each significant change should be recorded with its date, description, and reason.

---

**Document maintenance:** All team members are responsible for keeping this strategy aligned with the testing activities actually performed. Replace placeholders with confirmed team information and update planned activities when the team's approach changes.