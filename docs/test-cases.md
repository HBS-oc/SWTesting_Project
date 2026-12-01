# Test design

A spreadsheet `docs/test-cases.xlsx` may replace this file. At least 10 test cases for each of the three primary modules.

## Test case matrix

| Test case ID | Requirement | Module | Level | Technique | Preconditions | Steps | Test data | Expected result | Actual result | Status | Automated test | Issue |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TC-USR-003 | USR-03 | USR | Unit | White-box - Boundary value testing | Login service and account repository are available; dependencies are mocked | Call the failed-login handling method five times and inspect the account's lock status | Five consecutive failed login attempts | Account is marked as locked after the fifth failed attempt | --- | Executed | JUnit 5 | --- |
| TC-USR-004 | USR-04 | USR | Unit | White-box - Boundary value testing | Session management service is available; time provider is mocked | Test the session validation method at 29 minutes and at 30 minutes of inactivity | 29 minutes; 30 minutes | Session remains valid at 29 minutes of inactivity and expires at 30 minutes | --- | Executed | JUnit 5 | --- |
| TC-USR-005 | USR-05 | USR | Unit | White-box - Branch testing | Authorization service is available | Call the authorization method using different user roles and resource ownership values | Student accessing own resource; Student accessing another student's resource; Recruiter accessing another company's resource; Coordinator accessing student and company resources | Students and Recruiters are restricted to their permitted resources; Coordinators can access all resources | --- | Executed | JUnit 5 | --- |
| TC-POS-005 | POS-01 | POS | Unit | White-box - Boundary value testing | Posting validation service is available | Call the seat validation method with values below, at, and above the permitted limits | 0, 1, 20, 21 seats | Values 1 and 20 pass validation; 0 and 21 fail validation | --- | Executed | JUnit 5 | --- |
| TC-POS-006 | POS-02 | POS | Unit | White-box - Boundary value testing | Posting validation service is available; date provider is controlled | Call the deadline validation method using past, current, and future dates | Yesterday, today, tomorrow | Past deadlines fail validation; today and future dates pass validation | --- | Executed | JUnit 5 | --- |
| TC-POS-007 | POS-05 | POS | Unit | White-box - Branch testing | Posting service and posting repository are available; repository is mocked | Call the posting ownership validation method with matching and non-matching recruiter/company ownership | Recruiter A and Company A; Recruiter A and Company B | The method permits access to the recruiter's own company's posting and rejects access to another company's posting | --- | Executed | JUnit 5 | --- |
| TC-APP-005 | APP-03 | APP | Unit | White-box - Condition testing | Application service and application repository are available; repository is mocked | Call the duplicate-application validation method when an active application exists and when none exists | Same student and posting with an existing active application; same student and posting without one | Existing active applications are detected and rejected; a new application is permitted when no active duplicate exists | --- | Executed | JUnit 5 | --- |
| TC-APP-006 | APP-06 | APP | Unit | White-box - State transition testing | Application status service is available | Call the status transition validation method with permitted and prohibited status changes | Valid and invalid application status transitions | Valid transitions are accepted; invalid transitions are rejected without changing the application status | --- | Executed | JUnit 5 | --- |
| TC-APP-007 | APP-07 | APP | Unit | White-box - Branch testing | Shortlisting service is available; threshold configuration and audit repository are mocked | Test shortlisting above and below the configured threshold, including an authorized override | Score above threshold; score below threshold; authorized override | Above-threshold applications can be shortlisted; below-threshold applications require an authorized override, which is recorded in the audit log | --- | Executed | JUnit 5 | --- |
| TC-APP-008 | APP-08 | APP | Unit | White-box - State transition testing | Application withdrawal service and application repository are available | Call the withdrawal method for an active application and inspect its resulting status | Application with status `SUBMITTED` | Application status changes to `WITHDRAWN` successfully | --- | Not executed | JUnit 5 | --- |
| TC-APP-009 | APP-08 | APP | Unit | White-box - State transition testing | Application withdrawal service and application repository are available | Call the withdrawal method for an application that is already withdrawn and verify its status remains unchanged | Application with status `WITHDRAWN` | Withdrawal is rejected; application remains `WITHDRAWN` | --- | Not executed | JUnit 5 | WITHDRAWN application can be withdrawn again |
| TC-APP-010 | APP-08 | APP | Unit | White-box - State transition testing | Application withdrawal service and application repository are available | Call the withdrawal method for an accepted application and verify its status remains unchanged | Application with status `ACCEPTED` | Withdrawal is rejected; application remains `ACCEPTED` | --- | Not executed | JUnit 5 | ACCEPTED application can be withdrawn |

## Requirement to Test Traceability Matrix

| Requirement | Test cases | Automated tests | Issues found | Covered? |
|---|---|---|---|---|
| USR-03 | TC-USR-003 | JUnit 5 | --- | Yes |
| USR-04 | TC-USR-004 | JUnit 5 | --- | Yes |
| USR-05 | TC-USR-005 | JUnit 5 | --- | Yes |
| POS-01 | TC-POS-005 | JUnit 5 | --- | Yes |
| POS-02 | TC-POS-006 | JUnit 5 | --- | Yes |
| POS-05 | TC-POS-007 | JUnit 5 | --- | Yes |
| APP-03 | TC-APP-005 | JUnit 5 | Student cannot re-apply to an open posting after a REJECTED application | Yes |
| APP-06 | TC-APP-006 | JUnit 5 | --- | Yes |
| APP-07 | TC-APP-007 | JUnit 5 | Score equal to the shortlist threshold is refused without an override | Yes |
| APP-08 | TC-APP-008, TC-APP-009, TC-APP-010 | JUnit 5 | ACCEPTED application can be withdrawn; WITHDRAWN application can be withdrawn again | Yes |

## Test Case Purpose

- **TC-APP-008:** Verifies that an active application can be withdrawn successfully.
- **TC-APP-009:** Verifies that an application already in the `WITHDRAWN` state cannot be withdrawn again.
- **TC-APP-010:** Verifies that an application in the `ACCEPTED` state cannot be withdrawn.

## Defect Report References

- **TC-APP-009:** WITHDRAWN application can be withdrawn again.
- **TC-APP-010:** ACCEPTED application can be withdrawn.