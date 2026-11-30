# AI usage log

One entry per meaningful use.

| Date | Member | Tool and model | Purpose | Prompt summary | Kept | Modified (how) | Rejected (why) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 29/11/2026 | Hamad | ChatGPT (GPT-6.2) | AI usage documentation | Assist in documenting and summarizing previous AI interactions throughout the testing process | AI usage log entries and Markdown table formatting | --- | --- |
| 28/11/2026 | Hamad | ChatGPT (GPT-6.2) | Understanding the system through static code analysis | Analyze the UniPlace source code to understand the system architecture, application flow and communication with the Matching and Compliance Engine. | Explanations of the system architecture, user roles and eligibility checking process. | Rewrote the explanations and findings and compared them with my manual review of the source code and README. | Gives me a base analysis and understanding of the code (not rejected) and this was done after running the code and testing how the system works |
| 28/11/2026 | Hamad | ChatGPT (GPT-6.2) | Test case documentation formatting | Organize and document my 10 performance test cases using the provided test case table format | Test case structure, descriptions and Markdown formatting. | Selected the testing scenarios, reviewed AI suggestions and rejected 3 added test cases that I didn't mention | Not rejected, It was purely used for formatting since documentation in github can get a bit chaotic |
| 28/11/2026 | Hamad | ChatGPT (GPT-6.2) | Creating and formatting the requirements traceability matrix | Map the 10 documented test cases to their corresponding requirement IDs using the provided table format. | Requirement-to-test-case mappings and Markdown formatting. | Used --- for fields that will be completed after test execution. | Wasn't rejected as it was pure formatting and mapping from already present data |
| 29/11/2026 | Hamad | ChatGPT (GPT-6.2) | JMeter configuration and authentication | Explain how to configure HTTP requests, manage session cookies and dynamically extract the CSRF token from the UniPlace login page. | HTTP Cookie Manager, HTTP Request Defaults and CSS Selector Extractor configuration. | Configured the base test plan manually in JMeter and verified the GET request using View Results Tree after learning extraction methods of the CSRF token. | Not rejected since it was mainly debugging and field extraction |
| 29/11/2026 | Hamad | ChatGPT (GPT-6.2) | JMeter dashboard generation | Troubleshoot HTML dashboard generation and incorrect concurrent user representation | CSV formatting, field names header and dashboard granularity configuration | Converted XML results to CSV and changed dashboard granularity to 1000 ms | More debugging it wasn't rejected but tested |
| 30/11/2026 | Hamad | ChatGPT GPT-6.2 | Internship posting load testing | Requested assistance configuring dynamic internship creation and publishing in JMeter | Dynamic posting ID extraction and CSRF token extraction | Adjusted the placement of extractors to retrieve the correct values | More debugging it wasn't rejected but tested |
| 30/11/2026 | Hamad | ChatGPT GPT-6.2 | Eligibility and matching testing | Requested assistance configuring HTTP requests and response assertions for the Engine endpoints | JSON request bodies and response assertions | Changed response assertions from regular expressions to substring matching | More debugging it wasn't rejected but tested |
| 30/11/2026 | Hamad | ChatGPT GPT-6.2 | Candidate ranking testing | Requested assistance generating 200 candidates dynamically in JMeter and validating ranking responses | Groovy script for candidate generation and JSR223 assertions | Configured the generated payload for 200 candidates and 10 available seats | Suggested using equals assertions however using the generated script will give more details |
| 30/11/2026 | Hamad | ChatGPT GPT-6.2 | User creation stress testing | Requested assistance configuring multiple thread groups and generating unique user accounts | Thread group configuration and dynamic user creation parameters | Corrected the CSRF parameter and adjusted thread group settings | More debugging it wasn't rejected but tested |
| 30/11/2026 | Hamad | ChatGPT GPT-6.2 | Tracking changes throughout testing | Requested assistance keeping track of changes made to test cases and JMeter configurations throughout the testing process | Summary of changes and reasons behind them | Reviewed and documented relevant changes in the test strategy | Only modified not rejected |

## Reflection
AI was used throughout the process and it assisted in creating test designs based on the test cases I have given it
it was mainly used for Jmeter configuration which assisted in the overall testing experience since I got introduced
to new concepts in Jmeter such as cssextractor which is a post processing tool that extract information from the
html file which made me able to bypass the csrf token.

All the test designs, verification and running the test and decision making was done by me and AI had no assistance in
intrepretation of the data. AI was used as a supporting tool and all the points written throughout documentation was 
written and then reformatted by AI in order to format it in Github tables appropriately.
