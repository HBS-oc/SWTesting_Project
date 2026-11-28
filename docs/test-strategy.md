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
