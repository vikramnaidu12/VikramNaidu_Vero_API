# Decisions

**Name:** Munisetty Vikram Naidu

**Date started:** 14th June 2026/4:05 PM

**Date submitted:** 14th June 2026/7:23 PM

In two or three sentences, describe your overall approach before getting into specifics.
What did you read first? What did you prioritise, and why?

I first read the README and reviewed the codebase to understand the project requirements and existing implementation.
I prioritised fixing compilation issues and failing functionality before improving the logic and adding meaningful tests.
---

## 1. Code & Design Decisions

**The codebase includes an `Auditable` abstract class that is not currently used by any
entity. What did you do with it, if anything? Walk through your reasoning — what is the
purpose of the Auditable pattern, what are the tradeoffs of using it versus not, and why
did you make the choice you did?**

I didn't make any changes to the Auditable class because it wasn't related to the functionality I was fixing. 
Its purpose is to keep common audit fields like created and updated timestamps in one place, which avoids duplicate 
code, but using it would require changing the existing entities and database structure. Since my focus was to fix
the transaction module and complete the required tasks, I decided to leave it as it is.


**`TransactionResponse` is used as the outbound DTO for the API. What changes did you
make to it, if any? Why does the shape of a response DTO matter — and what is the risk
of returning an entity directly from a controller?**

I didn't make any changes to TransactionResponse because it was already suitable for the current requirements.
Using a response DTO is important because it lets us control what data is sent to the client, while returning an entity 
directly can expose internal fields and tightly couple the API to the database model.


**The `BudgetCalculator` requires grouping and sorting data. What data structure or
approach did you choose to implement it? Walk through the alternatives you considered
and why you landed where you did.**

I used a Map<Category, BigDecimal> to group transactions by category and calculate the total amount for each one. 
After that, I sorted the results in descending order and stored them in a LinkedHashMap so the order would be preserved.
I also considered using nested loops, but using a map with Java Streams made the code simpler, easier to read, 
and easier to maintain.


**Were there any decisions you made that are not covered by the questions above? Describe
the most significant one and your reasoning.**

One important decision I made was to keep the changes as small as possible instead of rewriting existing code. 
I focused only on fixing the bugs, completing the unfinished logic, and adding meaningful tests so that the project
remained stable and easier to understand.


---

## 2. Bug Fixes & Issues Found

**Describe each problem you found in the codebase. For each one: where was it, how did
you identify it, what did it cause, and how did you fix it?**

1.Monthly spend calculation:
   I found that transactions on the first day of the month were not being included because of the date filtering logic. 
   This caused incorrect monthly totals. I fixed the condition so that transactions from the entire month are included.
2.BudgetCalculator implementation:
   The BudgetCalculator method was incomplete and always returned an empty result. This meant the top spending 
   categories could not be calculated. I implemented the grouping, summing, sorting, and limiting logic.
3.Compilation issue:
   I found a method that referred to a repository method which did not exist. This caused a compilation error. 
   Since it was unused, I removed it instead of adding unnecessary code.
4.Test coverage:
   The candidate test file only contained a placeholder test, so it would not catch regressions. 
   I replaced it with meaningful tests covering the functionality I implemented.


**Were there any problems you noticed but chose not to fix? If so, explain why.**

No, I focused on fixing the critical issues that were directly related to the functionality I was tasked with.

--- 

## 3. Testing Decisions
    
**What tests did you write in `TransactionCandidateTest.java`? For each test, explain
what behaviour it validates and why you chose to cover that behaviour.**

I wrote tests for the BudgetCalculator to verify that it correctly handles an empty transaction list, returns an empty 
result when top N is zero, and correctly sums transactions belonging to the same category. I chose these tests because 
they validate the core logic I implemented and help catch regressions in the aggregation behaviour.

**What did you deliberately not test, and why? If you had more time, what would be the
next most important test to add?**

I did not test the controller layer or database integration because I wanted to focus on the core logic that
I implemented. If I had more time, I would add tests for the API endpoints and more edge cases, such as invalid 
inputs and months with no transactions.

**What is the difference between what `TransactionServiceTest` covers and what your
`TransactionCandidateTest` covers? Are they testing the same things?**

No, they are not testing the same things. TransactionServiceTest uses Mockito to mock the repository and focuses on 
testing the service layer logic, while TransactionCandidateTest directly tests the functionality
I implemented in the BudgetCalculator. The service tests verify the service behaviour, whereas my tests ensure that 
the aggregation and sorting logic works correctly.
---

## 4. AI Tool Usage

AI tool usage is expected and encouraged. Using AI is not cheating — it is a core skill
of modern engineering. What we are evaluating is whether you used it thoughtfully:
whether you understood and verified what it produced, and whether you can recognise
when its output should not be trusted.

**Which AI tools did you use? (e.g. ChatGPT, Claude, GitHub Copilot, Cursor, other)**

I used ChatGPT to discuss approaches and clarify implementation details during the project.

**Give two or three specific examples of how you used AI on this project. For each:
what did you prompt it with, what did it return, and what did you accept, change, or
reject?**

I used AI to discuss approaches for the budget calculation. I asked how I could group transactions by category and calculate
the total amount for each category. It suggested using a Map and Java Streams for grouping and summing, which gave 
me a good direction. I compared the idea with the existing code and implemented the approach that best fit the project.

**Describe a moment where AI gave you something wrong, incomplete, or subtly misleading.
How did you catch it, and what did you do?**

When I asked AI about implementing the budget calculation, it suggested an approach that was technically correct but 
didn't fully match the existing project structure. I caught this by comparing the suggestion with the existing 
code and project requirements. Instead of using it directly, I modified the approach so that it fit 
the project and worked correctly with the existing implementation.

**What is your general philosophy on using AI when writing backend code? Where does it
help, and where do you not trust it?**

I believe AI is a powerful tool for generating ideas, providing code snippets, and helping with problem-solving.
It can speed up development and offer solutions that I might not have thought of. However, I do not trust AI to produce
perfect code or to understand the specific context of my project without guidance. I always review and test any 
AI-generated code to ensure it meets the requirements and fits well with the existing codebase. I see AI as an assistant
that can enhance my work, but I take full responsibility for the final implementation.

---

## 5. What You'd Do Next

**If you had two more days on this project, what would you build or fix first?
List in priority order, with one sentence of justification for each.**

1.Add integration tests to verify the complete flow from the controller to the database and catch data access issues.
2.Add controller-level tests to validate request handling, validation, and response codes.
3.Improve test coverage by adding more edge cases for monthly spend and budget calculations.

**What is the biggest remaining risk or weakness in the code you have submitted?**

The biggest remaining weakness is the limited test coverage. I tested the functionality I implemented, but with more time I would add more controller and integration tests to cover the complete application flow and additional edge cases.
