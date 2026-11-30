# Test strategy

Presented at M1 and kept up to date. The structure is yours; it must at least cover the points below.

## 1. Risks and scope

### Risks

The testing strategy prioritises areas where defects could have a significant impact on system functionality, security, or data integrity.

| Risk | Potential impact | Priority |
|---|---|---|
| Authentication and account locking | Unauthorised access or legitimate users being unable to log in | High |
| Session management | Users retaining access after their sessions should expire | High |
| Role-based access control | Users accessing information or functions outside their permissions | High |
| Posting validation | Invalid postings, deadlines, or seat quantities being accepted | High |
| Company ownership validation | Recruiters modifying postings belonging to other companies | High |
| Application processing | Duplicate applications or incorrect application statuses | High |
| Shortlisting decisions | Candidates being incorrectly accepted or rejected based on eligibility thresholds | High |
| Portal–Engine communication | Incorrect results or failures when the Engine is unavailable | Medium–High |
| Performance and reliability | Slow responses or failures under concurrent usage | Medium–High |
| AI Assistant security | Prompt injection or inappropriate handling of user-provided content | Medium–High |

### Scope

Testing will focus on the three selected functional modules: Users and Access (USR), Postings (POS), and Applications (APP).

The team will also consider relevant non-functional requirements, particularly performance, security, and reliability. The Portal will be examined through its source code, while the Matching & Compliance Engine will be tested through its API and its integration with the Portal.

The main objective is to identify defects that cause the system to behave differently from the supplied project requirements.

## 2. Primary modules (three) and why

The team selected the following three modules because they represent important parts of the UniPlace application workflow and contain business rules that require thorough testing.

| Module | Description | Reason for selection |
|---|---|---|
| **USR – Users and Access** | Handles user authentication, sessions, account management, and permissions. | Authentication and authorisation are essential for protecting user accounts and ensuring that Students, Recruiters, and Coordinators can only access permitted resources. |
| **POS – Postings** | Handles the creation, validation, and management of internship postings. | Incorrect posting information, invalid deadlines, or incorrect seat limits could affect the availability and validity of internship opportunities. |
| **APP – Applications** | Handles student applications and recruiter decisions throughout the application lifecycle. | Application processing involves several important business rules, including duplicate prevention, status transitions, shortlisting thresholds, and withdrawal restrictions. |

These modules were selected because defects within them could directly affect the main functionality of UniPlace, compromise access permissions, or result in incorrect application processing.

## 3. Test levels, techniques and tools, and why

The team will use multiple testing levels and techniques to evaluate the system from individual methods to complete application workflows.

### Test levels

| Test level | Application | Why it is used |
|---|---|---|
| **Unit testing** | Portal business logic and individual methods. | To verify that individual methods correctly implement specific requirements, such as account locking, validation rules, and application status changes. |
| **Integration testing** | Interactions between Portal services, repositories, and the Engine. | To identify defects caused by components not communicating or exchanging information correctly. |
| **API testing** | Matching & Compliance Engine REST endpoints. | To verify that the Engine accepts valid requests, rejects invalid inputs, and returns responses that follow the OpenAPI contract. |
| **System testing** | Complete UniPlace workflows through the application. | To evaluate whether the system behaves correctly from the user's perspective. |

### Testing techniques

| Technique | Testing approach | Why it is used |
|---|---|---|
| **White-box testing** | Examine the Portal's internal code, methods, conditions, and execution paths. | To identify implementation errors and verify that important code paths behave correctly. |
| **Black-box testing** | Test the Engine API and application behaviour without relying on internal implementation details. | To verify externally observable behaviour against the requirements and API contract. |
| **Boundary-value analysis** | Test values at, below, and above defined limits. | To identify errors around limits, such as five failed login attempts or permitted posting seat quantities. |
| **Equivalence partitioning** | Divide inputs into valid and invalid groups and select representative values. | To reduce unnecessary test cases while checking different categories of input. |
| **State-transition testing** | Test permitted and prohibited changes between application states. | To verify that applications cannot enter invalid states or perform prohibited actions. |
| **Negative testing** | Provide invalid inputs or attempt unauthorised actions. | To ensure the system handles incorrect requests safely and prevents prohibited operations. |

### Testing tools

| Tool | Purpose | Why it is used |
|---|---|---|
| **JUnit 5** | Automated Java tests. | Supports repeatable execution of test cases and verification of expected results. |
| **Mockito** | Mocking dependencies. | Allows selected components to be tested without relying on every external dependency. |
| **Maven Wrapper** | Build and execute Portal tests. | Provides a consistent way to run the project's automated tests. |
| **JaCoCo** | Code coverage measurement. | Helps identify which parts of the Portal code are exercised by automated tests. |
| **Postman / curl** | Engine API testing. | Allows direct submission of API requests and inspection of responses. |
| **Git and GitHub** | Version control and collaboration. | Tracks code changes, test implementation, and reported defects. |
| **GitHub Actions** | Automated test execution. | Runs the available test workflow when changes are pushed to the repository. |

## 4. Team organisation and Git workflow

### Team organisation

The team will divide testing responsibilities to ensure that test design, implementation, execution, and defect reporting are distributed.

| Responsibility | Assigned member |
|---|---|
| Test strategy and coordination | All Members |
| USR module testing | Yyan |
| POS module testing | Yyan |
| APP module testing | Yyan |
| Engine API and integration testing | Hamad |
| Defect reproduction and reporting | All team members |

All members are responsible for reviewing test cases, verifying results, reproducing suspected defects, and maintaining supporting evidence.

### Git workflow

The team will use GitHub as the central repository for source code, automated tests, documentation, and defect tracking.

The planned workflow is:

1. Each member works on an assigned testing task.
2. Changes are developed in separate branches where appropriate.
3. Members commit their changes using descriptive commit messages.
4. Changes are reviewed before being merged into the main branch.
5. GitHub Issues are used to report and track confirmed defects.
6. GitHub Actions is used to execute the available automated test workflow on pushes.
7. The final project version is identified using the required `final` repository tag.

The team will also ensure that API keys and the `portal/data` directory are not committed to the repository.

## 5. Changes along the way (date, what changed, why)

The testing strategy may change throughout the project as the team discovers defects, identifies missing test coverage, or receives feedback.

Any significant change will be documented below, including its date and reason.

| Date | What changed | Why it changed |
|---|---|---|
| To be updated | Initial selection of USR, POS, and APP as the primary testing modules. | To establish the main functional areas for the team's testing activities. |
| To be updated | Additional test cases or testing techniques introduced. | To address uncovered requirements or risks identified during test design and execution. |
| To be updated | Changes to testing priorities or test levels. | To respond to discovered defects, test results, or gaps in coverage. |

Further changes will be recorded as the project progresses. Only changes that actually occur should be added to this table.