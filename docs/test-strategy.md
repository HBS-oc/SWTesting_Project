# Test strategy

Presented at M1 and kept up to date. The structure is yours; it must at least cover the points below.

## Risks and scope
 The system may experience performance issues with increased 
 concurrent users and fail to respond in appropriate response times which can affect 
 system quality through its availability which can affect application processes.
 The testing will focus on certain system performances on different workloads (Stress, Load, Soak, etc.)
## Primary modules (three) and why
APP, USR, POS since all 3 are the main workflow where most of the traffic of the system
is directed through those, which creates a good place to test workloads on the system. Thus,
ignoring testing on these 3 modules can create an amplified severity even though it might be
a low or medium severity.
## Test levels, techniques and tools, and why
System-level testing since its a performance test and using a black-box approach
using an external tool and check the system’s health throughout the testing 
based on its recovery and stress handling.

Mainly Jmeter since we took it in a lab previously and will simulate concurrent users 
with results on a dashboard which will be screenshot and documented in the github reports 
since it shows areas of data such as response time, throughput and error rate.

## Team organisation and Git workflow
Hamad: Performance testing       APP, USR, POS

Yyan: Unit testing               APP, USR, POS

Saeed: Integration testing       APP, USR, POS

Git Workflow: Each member will contribute their findings and document them in the form of github issues

## Changes along the way (date, what changed, why)
| Date | What changed | Why |
| --- | --- | --- |
| 29/11/2026 | Replaced internship posting volume testing with internship creation and publishing load testing in TC-POS-001 | To test actual business operations under concurrent workloads |
| 29/11/2026 | Added CSRF token extraction and HTTP Cookie Manager to the Portal test configurations | To maintain authenticated sessions and allow successful POST requests |
| 29/11/2026 | Configured multiple thread groups for spike and stress testing | To simulate increasing workloads and monitor system recovery after reducing the number of concurrent users |
| 30/11/2026 | Added dynamic posting ID extraction and unique internship titles to TC-POS-001 | To allow concurrent users to create and publish different internship postings |
| 30/11/2026 | Changed Engine response assertions from regular expressions to substring matching in TC-APP-002 | To correctly validate JSON responses and prevent incorrect assertion failures |
| 30/11/2026 | Added dynamic candidate generation and ranking assertions to TC-APP-003 | To generate 200 candidates and verify that the Engine returns correctly ranked results |
| 30/11/2026 | Replaced TC-APP-004 Application Status Stress Testing with TC-USR-003 User Creation Stress Testing | Application status testing required extensive preparation of unique application records |
| 30/11/2026 | Replaced TC-APP-001 Application Submission Load Testing with Candidate Ranking Soak Testing | Application submission limits made repeated submissions difficult and previous connection errors in candidate ranking required further investigation |
| 30/11/2026 | Reduced the planned duration of TC-APP-001 from 60 minutes to 30 minutes | To complete sustained performance testing within the project deadline |
| 30/11/2026 | Updated the requirement traceability matrix to reflect the replaced test cases and discovered defects | To maintain consistency between requirements, automated tests and reported GitHub issues |

Note: Some of these functioanlities were heavily AI assisted such as CSRF token / ID extraction / Engine response assertion using JSR223 for different tests