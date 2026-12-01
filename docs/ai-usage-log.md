# AI Usage Log

| Date | Member | Tool and model | Purpose | Prompt summary | Kept | Modified (how) | Rejected (why) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 01/12/2026 | Jassem Rayed | ChatGPT (GPT-6.2) | Understand project requirements | Explain AI evaluation requirements and testing approach | AI testing strategy | Focused on relevant AI requirements | Unnecessary testing outside assigned scope |
| 01/12/2026 | Jassem Rayed | ChatGPT (GPT-6.2) | Manual AI evaluation | Guide motivation letter, caching and prompt injection tests | Test scenarios and expected results | Recorded actual results from the running system | Treating simulated results as proof of real-model behaviour |
| 01/12/2026 | Jassem Rayed | ChatGPT (GPT-6.2) | Generate JUnit tests | Generate tests for invalid AI response structures | Three response parser tests | Formatted and executed tests locally | None |
| 01/12/2026 | Jassem Rayed | ChatGPT (GPT-6.2) | Prompt security testing | Generate tests for personal data, internal thresholds and inconsistent prompts | Three prompt builder tests | Replaced protected constructors with Mockito mock objects | Original constructor-based code because it failed compilation |
| 01/12/2026 | Jassem Rayed | ChatGPT (GPT-6.2) | Defect reporting | Prepare GitHub reports from observed failures | Six defect reports | Grouped related feedback validation failures into one issue | Unverified findings |
| 01/12/2026 | Jassem Rayed | ChatGPT (GPT-6.2) | Documentation | Organise AI test cases and results | Test case matrix and traceability matrix | Used actual scores, test results and issue numbers | Unsupported results |

## Verification

All reported AI defects were supported by manual testing or executed JUnit tests. AI-generated test code was reviewed and run locally before reporting defects. The initial prompt builder tests failed compilation because of protected constructors; this was corrected using Mockito.

Manual evaluations used the simulated AI provider. No student information was transmitted to an external AI provider during testing.