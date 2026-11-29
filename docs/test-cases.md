# Test design

A spreadsheet `docs/test-cases.xlsx` may replace this file. At least 10 test cases for each of the three primary modules.

## Test case matrix

| Test case ID | Requirement | Module | Level | Technique | Preconditions | Steps | Test data | Expected result | Actual result | Status | Automated test | Issue |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TC-USR-001 | USR-01 | USR | System | Black-box - Load testing | Portal running with a valid user account | Simulate 50 concurrent virtual users repeatedly logging in for 5 minutes and measure response times and error rate | 50 concurrent virtual users using the same valid account | All login attempts ran successfully without errors | 75521 login attempts with 0% error rate average login response time of 134.43 ms 95th percentile of 194 ms and maximum response time of 344 ms | Pass | tests/performance/TC-USR-001 - Concurrent User Logins.jmx | --- |
| TC-USR-002 | USR-01 | USR | System | Black-box - Spike testing | Portal running with a valid user account | Suddenly increase concurrent virtual users from 10 to 100 for 60 seconds and return to 10 users to monitor system recovery | 100 concurrent virtual users using the same valid account | System handles the sudden increase without crashing and recovers after the spike | 57371 login attempts with 0% error rate average login response time of 98.66 ms 95th percentile of 266 ms and maximum response time of 432 ms | Pass | tests/performance/TC-USR-002 - Login Spike Testing.jmx | --- |
| TC-POS-001 | POS-04, PERF-01 | POS | System | Black-box - Volume testing | Existing database records and 1000 additional internship applications | Repeatedly access the postings page and measure rendering time | Existing database records and 1000 additional internship applications | 95th percentile rendering time does not exceed 2 seconds | --- | Not executed | --- | --- |
| TC-POS-002 | POS-06 | POS | System | Black-box - Load testing | Portal running with available internship postings | Simulate 50 concurrent virtual users searching for internships for 5 minutes | 50 concurrent virtual users and internship search filters | Searches return correct results without unexpected errors | 396062 internship search requests with 0% error rate average search response time of 37.13 ms 95th percentile of 41 ms and maximum response time of 118 ms | Pass | tests/performance/TC-POS-002 - User Searching for internships.jmx | --- |
| TC-POS-003 | POS-06 | POS | System | Black-box - Stress testing | Portal running with available internship postings | Gradually increase concurrent virtual users from 50 to 200 over 5 minutes and reduce the workload to 50 users for 2 minutes to monitor recovery | 50, 100, 150 and 200 concurrent virtual users | Identify performance degradation and system behaviour under excessive load and recovery after reducing the workload | 551937 internship search requests with 0% error rate average search response time of 85.04 ms 95th percentile of 159 ms and maximum response time of 469 ms | Pass | tests/performance/TC-POS-003 - Stress Testing User Searching for internships.jmx | --- |
| TC-POS-004 | POS-06 | POS | System | Black-box - Soak testing | Portal running with available internship postings | Maintain concurrent internship searches for 60 minutes and monitor performance | 50 concurrent users for 60 minutes | Identify any performance degradation, resource leaks or unexpected failures over time | 4026042 internship search requests with 0% error rate average search response time of 44.44 ms 95th percentile of 54 ms and maximum response time of 256 ms | Pass | tests/performance/TC-POS-004 - Soak Testing User Searching for internships.jmx | --- |
| TC-APP-001 | APP-01, PERF-03 | APP | System | Black-box - Load testing | Portal and engine running with eligible students and open postings | Simulate 50 concurrent users browsing postings and submitting applications for 5 minutes | 50 concurrent users and eligible application data | Zero errors and no response time exceeding 3 seconds | --- | Not executed | --- | --- |
| TC-APP-002 | APP-04, PERF-02 | APP | System | Black-box - Performance testing | Matching and Compliance Engine running | Repeatedly send eligibility and matching requests and measure their response times separately | Valid student and internship data | 95th percentile response time does not exceed 200 ms for either operation | --- | Not executed | --- | --- |
| TC-APP-003 | APP-09, PERF-02 | APP | System | Black-box - Performance testing | Matching and Compliance Engine running with candidate data | Execute candidate ranking repeatedly and measure response times | 200 candidates | 95th percentile response time does not exceed 500 ms | --- | Not executed | --- | --- |
| TC-APP-004 | APP-10, PERF-01, PERF-05 | APP | System | Black-box - Volume testing | Existing database records and 1000 additional internship applications | Access the application list, measure rendering time and verify pagination | Existing database records and 1000 additional internship applications | 95th percentile rendering time does not exceed 2 seconds and the application list is paginated or limited | --- | Not executed | --- | --- |

## Requirement to test traceability matrix

| Requirement | Test cases | Automated tests | Issues found | Covered? |
| --- | --- | --- | --- | --- |
| USR-01 | TC-USR-001, TC-USR-002 | --- | --- | Yes |
| POS-04 | TC-POS-001 | --- | --- | Yes |
| POS-06 | TC-POS-002, TC-POS-003, TC-POS-004 | --- | --- | Yes |
| APP-01 | TC-APP-001 | --- | --- | Yes |
| APP-04 | TC-APP-002 | --- | --- | Yes |
| APP-09 | TC-APP-003 | --- | --- | Yes |
| APP-10 | TC-APP-004 | --- | --- | Yes |
| PERF-01 | TC-POS-001, TC-APP-004 | --- | --- | Yes |
| PERF-02 | TC-APP-002, TC-APP-003 | --- | --- | Yes |
| PERF-03 | TC-APP-001 | --- | --- | Yes |
| PERF-05 | TC-APP-004 | --- | --- | Yes |
|  |  |  |  |  |
