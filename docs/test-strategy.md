## AI Assistant Evaluation Strategy

**Responsible member:** Jassem Rayed
**Branch:** testing/ai-evaluation
**Date:** 01/12/2026

### Scope
Evaluate the UniPlace AI Assistant, focusing on feedback generation, response validation, caching, privacy and prompt construction.

### Risks
- Exposure of confidential student information.
- Invalid AI-generated responses.
- Incorrect feedback caused by caching.
- Manipulation through prompt injection.
- Inconsistent prompt instructions.

### Testing levels and techniques

| Level | Technique | Tool |
| --- | --- | --- |
| System | Black-box testing | UniPlace Portal |
| System | Repeated evaluation | Simulated AI Assistant |
| Unit | White-box testing | JUnit 5 |
| Unit | Invalid input and boundary testing | JUnit 5 |
| Unit | Privacy testing | Mockito |
| Static | Source code inspection | VS Code |

### Process
1. Review AI requirements and source code.
2. Evaluate the provided motivation letters.
3. Repeat evaluations to check consistency.
4. Implement and execute automated tests.
5. Report reproducible defects in GitHub Issues.
6. Document results and limitations.

### Git workflow
All AI evaluation tests and documentation are maintained in the testing/ai-evaluation branch. Defects are reported through GitHub Issues and assigned to the discovering member.

### Results
- 11 designed test cases.
- 6 newly implemented JUnit tests.
- 6 reported defects: #5, #6, #7, #8, #9, #10.

### Strategy changes

| Date | Change | Reason |
| --- | --- | --- |
| 01/12/2026 | Used a different student account for prompt injection testing | Incorrect caching prevented independent letter evaluation |
| 01/12/2026 | Introduced Mockito mock objects | Protected constructors prevented test compilation |
| 01/12/2026 | Grouped related feedback validation failures | Avoid duplicate defect reports |

### Limitations
Manual testing was performed using the simulated provider. Real-model nondeterminism, provider timeout and post-cache score consistency were not evaluated. Privacy defects were verified using fictional data at prompt-generation level.