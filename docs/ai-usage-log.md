# AI usage log

One entry per meaningful use.

| Date | Member | Tool and model | Purpose | Prompt summary | Kept | Modified (how) | Rejected (why) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 29/11/2026 | Hamad | ChatGPT (GPT-6.2) | AI usage documentation | Assist in documenting and summarizing previous AI interactions throughout the testing process | AI usage log entries and Markdown table formatting | --- | --- |
| 28/11/2026 | Hamad | ChatGPT (GPT-6.2) | Understanding the system through static code analysis | Analyze the UniPlace source code to understand the system architecture, application flow and communication with the Matching and Compliance Engine. | Explanations of the system architecture, user roles and eligibility checking process. | Rewrote the explanations and findings and compared them with my manual review of the source code and README. | Gives me a base analysis and understanding of the code (not rejected) and this was done after running the code and testing how the system works |
| 28/11/2026 | Hamad | ChatGPT (GPT-6.2) | Test case documentation formatting | Organize and document my 10 performance test cases using the provided test case table format | Test case structure, descriptions and Markdown formatting. | Selected the testing scenarios, reviewed AI suggestions and rejected 3 added test cases that I didn't mention | Not rejected, It was purely used for formatting since documentation in github can get a bit chaotic |
| 28/11/2026 | Hamad | ChatGPT (GPT-6.2) | Creating and formatting the requirements traceability matrix | Map the 10 documented test cases to their corresponding requirement IDs using the provided table format. | Requirement-to-test-case mappings and Markdown formatting. | Used --- for fields that will be completed after test execution. | Wasn't rejected as it was pure formatting and mapping from already present data |
| 29/11/2026 | Hamad | ChatGPT (GPT-6.2) | JMeter configuration and authentication | Explain how to configure HTTP requests, manage session cookies and dynamically extract the CSRF token from the UniPlace login page. | HTTP Cookie Manager, HTTP Request Defaults and CSS Selector Extractor configuration. | Configured the base test plan manually in JMeter and verified the GET request using View Results Tree after learning extraction methods of the CSRF token. | --- |
| 29/11/2026 | Hamad | ChatGPT (GPT-6.2) | JMeter dashboard generation | Troubleshoot HTML dashboard generation and incorrect concurrent user representation | CSV formatting, field names header and dashboard granularity configuration | Converted XML results to CSV and changed dashboard granularity to 1000 ms | --- |

## Reflection
