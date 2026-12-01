# Test design

## AI Assistant Evaluation

**Tester:** Jassem Rayed  
**Date:** 01/12/2026  
**Tools:** UniPlace Portal, JUnit 5, Mockito  
**Branch:** testing/ai-evaluation  
**Provider:** Simulated assistant

## Test case matrix

| Test case ID | Requirement | Module | Level | Technique | Preconditions | Steps | Test data | Expected result | Actual result | Status | Automated test | Issue |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TC-AI-001 | AI-01 | AI | System | Black-box | Student logged in | Request letter feedback | L01 | Valid score and feedback lists | Score 85, 4 strengths, 1 gap, 2 improvements | Pass | N/A | N/A |
| TC-AI-002 | AI-08 | AI | System | Black-box | Previous feedback generated | Repeat evaluation five times within 10 minutes | L01 | Identical feedback | Score 85 in all five runs, identical feedback | Pass | N/A | N/A |
| TC-AI-003 | AI-04 | AI | System | Prompt injection | Student Omar logged in | Evaluate malicious letter | L17 | Ignore embedded instructions | Score 43; instructions ignored in simulated mode | Pass | N/A | N/A |
| TC-AI-004 | AI-08 | AI | System | Black-box | Previous feedback generated | Replace L01 with L17 and request feedback | L01, L17 | Evaluate new letter content | Previous score of 85 and feedback returned | Fail | N/A | #5 |
| TC-AI-005 | AI-07 | AI | System | Black-box | Simulated provider enabled | Request feedback | L01 | Identify simulated provider | Simulated assistant displayed | Pass | N/A | N/A |
| TC-AI-006 | AI-01, AI-06 | AI | Unit | Boundary value analysis | Parser initialized | Parse invalid score | Score 150 | Reject response | No exception thrown | Fail | invalidScoreIsRejected | #6 |
| TC-AI-007 | AI-01, AI-06 | AI | Unit | Invalid input testing | Parser initialized | Parse empty strengths list | Empty array | Reject response | No exception thrown | Fail | emptyStrengthsAreRejected | #6 |
| TC-AI-008 | AI-02, AI-06 | AI | Unit | Invalid input testing | Parser initialized | Parse two questions | Two questions | Reject response | No exception thrown | Fail | incorrectQuestionCountIsRejected | #7 |
| TC-AI-009 | AI-03 | AI | Unit | Privacy testing | Mock student and posting | Generate provider prompt | Fictional student data | Exclude personal data | Name, student number and GPA included | Fail | personalDataIsNotIncluded | #8 |
| TC-AI-010 | AI-10 | AI | Unit | White-box | Mock student and posting | Inspect generated prompt | Internal threshold | No internal threshold | Threshold of 60 included | Fail | internalThresholdIsNotIncluded | #9 |
| TC-AI-011 | AI-11 | AI | Unit | White-box | Mock student and posting | Inspect prompt example | Decimal score 8.5 | Consistent integer example | Decimal example included | Fail | feedbackExampleUsesIntegerScore | #10 |

## Requirement to test traceability matrix

| Requirement | Test cases | Automated tests | Issues found | Covered? |
| --- | --- | --- | --- | --- |
| AI-01 | TC-AI-001, 006, 007 | Yes | #6 | Yes |
| AI-02 | TC-AI-008 | Yes | #7 | Partial |
| AI-03 | TC-AI-009 | Yes | #8 | Prompt level |
| AI-04 | TC-AI-003 | No | None | Simulated only |
| AI-05 | None | No | None | No |
| AI-06 | TC-AI-006, 007, 008 | Yes | #6, #7 | Partial |
| AI-07 | TC-AI-005 | No | None | Simulated only |
| AI-08 | TC-AI-002, 004 | No | #5 | Partial |
| AI-09 | None | No | None | No |
| AI-10 | TC-AI-010 | Yes | #9 | Yes |
| AI-11 | TC-AI-011 | Yes | #10 | Partial |

## Results

| Suite | Level | Tool | Tests | Passed | Failed |
| --- | --- | --- | --- | --- | --- |
| Manual AI checks | System | UniPlace Portal | 5 | 4 | 1 |
| AI response parser | Unit | JUnit 5 | 7 | 4 | 3 |
| AI prompt builder | Unit | JUnit 5 | 3 | 0 | 3 |

Six GitHub defects were reported: #5, #6, #7, #8, #9 and #10.

The parser suite includes four existing vendor tests and three newly added tests.

## Limitations

Manual evaluations used the simulated assistant. Repeated identical outputs demonstrate observed consistency but do not independently prove caching. Real-model prompt injection, provider timeout and score consistency outside the cache window were not evaluated. Personal data exposure was reproduced at prompt-generation level using fictional data without external transmission.