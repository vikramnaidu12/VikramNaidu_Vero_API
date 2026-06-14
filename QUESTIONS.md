# Questions

Answer each question in your own words. Aim for three to eight sentences per answer —
enough to show that you understand the concept, not so much that you are restating a
textbook entry. We are looking for clarity of thinking, not exhaustive coverage.

---

## Java & Object-Oriented Design

**1.** The `Auditable` abstract class in this codebase uses `@MappedSuperclass`. Explain
what this annotation tells JPA, and describe what would happen to the database schema if
you removed it. Why is it better to put `createdAt` and `updatedAt` in a shared abstract
class rather than adding those fields directly to `Transaction` and `Account` separately?

@MappedSuperclass tells JPA that the fields in the abstract class should be inherited by its child entities, 
but the abstract class itself should not have a separate database table. If it were removed, those common fields might
not be mapped correctly, leading to changes in the database schema or missing columns in the child tables. Keeping
createdAt and updatedAt in a shared abstract class avoids duplicate code and ensures that common fields are managed 
consistently across entities like Transaction and Account.

**2.** `TransactionService` is defined as a Java interface, with `TransactionServiceImpl`
as its only implementation. A new engineer on the team asks: "Why bother with the interface
if there's only one implementation? Isn't it just extra boilerplate?" How do you respond?
Give at least one concrete scenario where the interface pays off.

An interface is useful even if there is only one implementation because it separates the contract from the implementation.
It makes the code easier to maintain, test, and extend without changing the classes that depend on it. For example, 
if the application later needs a different implementation, such as one that reads data from an external API instead of 
the database, we can add a new implementation without changing the controller or other dependent code.


**3.** `Category` is modelled as an enum rather than a plain `String` field on
`Transaction`. What does storing it as `@Enumerated(EnumType.STRING)` in the database
actually produce in the table? What would go wrong if a future developer added a new
category value to the enum but forgot to handle database migration?

Using @Enumerated(EnumType.STRING) stores the enum value as text in the database, so a category like FOOD is saved as 
"FOOD" instead of a numeric value. This makes the data easier to read and avoids problems if the order of enum 
values changes. If a new category is added but the database or related logic is not updated properly, it can lead to 
errors or inconsistent data when the application reads or processes those values.


**4.** `BudgetCalculator` is a `final` class with a private constructor and a single
static method. What pattern is this, and why is it appropriate for this specific utility?
In your implementation, what data structure did you use as an intermediate step before
building the final sorted map, and why?

This follows the utility class pattern because BudgetCalculator provides a reusable method and does not need to be 
instantiated. In my implementation, I used a Map<Category, BigDecimal> as an intermediate step to group transactions 
by category and calculate the total amount for each category. This made it easy to aggregate the values, sort them, 
and then build the final sorted map.

---

## Spring Boot & REST API Design

**5.** The original `POST /api/transactions` endpoint returned a `ResponseEntity<Transaction>`
rather than a `ResponseEntity<TransactionResponse>`. Explain specifically what was wrong
with this. What does a DTO (data transfer object) protect against, and what risks does
returning an entity directly introduce?

Returning a ResponseEntity<Transaction> exposes the internal structure of the entity, which can create security 
risks and tightly couple the API to the database model. A DTO lets us control exactly what data is sent to the client, 
so sensitive or unnecessary fields are not exposed. Using a TransactionResponse also makes it easier to change the 
internal entity later without affecting the API response.

**6.** When a `POST` request arrives at `TransactionController`, describe the complete
journey from HTTP request to database insert. Name each layer the request passes through,
what each layer is responsible for, and what would happen if the `@Valid` annotation were
removed from the method parameter.


When a POST request arrives, it first goes through the Spring DispatcherServlet, which routes it to the appropriate 
method in TransactionController. The request body is converted into a TransactionRequest object, and the @Valid
annotation checks that the data satisfies the validation rules. If the validation succeeds, the controller calls the
service layer, which applies the business logic and then uses the repository to save the transaction through JPA. 
If @Valid were removed, invalid data could reach the service and be stored in the database, leading to incorrect 
data or runtime errors.

**7.** Spring Boot uses `@RestController`, `@Service`, and `@Repository` as stereotype
annotations. They all ultimately do the same thing (register a bean). Why does Spring
provide three different annotations instead of one? What does the distinction communicate
to a developer reading the code?

Spring provides different stereotype annotations to indicate the role of each class in the application architecture. 
@RestController is used for handling HTTP requests and responses, @Service contains the business logic, and @Repository
interacts with the database. This distinction helps developers understand the purpose of each class at a glance, 
making the code easier to read and maintain. It also makes the application structure clearer by separating 
responsibilities across different layers.


**8.** The `GET /api/transactions/monthly-spend` endpoint accepts `year` and `month` as
query parameters. What HTTP status code should this endpoint return if `month=13` is
passed? Who is responsible for validating it — the controller, the service, or Spring
itself — and how would you implement that validation?

If month=13 is passed, the endpoint should return a 400 Bad Request status code because the client has provided invalid input.
The request should be validated before the business logic is executed, typically at the controller level using Spring's
validation features. This can be implemented by checking that the month is between 1 and 12 or by using validation
annotations such as @Min(1) and @Max(12), allowing Spring to reject invalid requests automatically.

---

## Data Access & SQL

**9.** `TransactionRepository` extends `JpaRepository<Transaction, Long>`. Spring Data JPA
can generate a query from a method named `findByAccountId`. Explain the mechanism behind
this — what is Spring doing at startup to turn that method name into SQL? When would you
write a `@Query` annotation instead of relying on derived query methods?

Spring Data JPA analyzes repository method names like findByAccountId when the application starts and automatically 
generates the corresponding query based on its naming conventions. This saves developers from writing simple 
SQL or JPQL queries manually. I would use @Query when the required query is too complex for a derived method name, 
such as when it involves joins, custom calculations, or more advanced filtering logic.


**10.** `calculateMonthlySpend` had a bug in the date boundary comparison. Describe the
bug in plain language — what was the incorrect behaviour, what caused it at the code level,
and what kind of test input reliably exposes this class of off-by-one error? Why is this
type of bug particularly common in date/time logic?

The bug was that transactions on the first day of the month were being excluded from the monthly spend calculation, 
so the totals were incorrect. At the code level, this happened because the logic used isAfter(startOfMonth),
which excludes the start date instead of including it. A test with a transaction dated on the first day of the month
reliably exposes this off-by-one error. These bugs are common in date and time logic because it is easy to confuse 
inclusive (>=) and exclusive (>) boundary conditions.


**11.** The application uses H2 in-memory for development. Describe exactly what you
would change to point this application at a PostgreSQL database in production. Be specific:
which files, which properties, and which Maven dependency. What is the risk of using
`spring.jpa.hibernate.ddl-auto=create-drop` in production?

To use PostgreSQL in production, I would update the database configuration in application.properties (or application.yml)
by changing the datasource URL, username, password, and Hibernate dialect to PostgreSQL settings. I would also add the 
PostgreSQL JDBC driver dependency to the pom.xml file. Finally, I would configure an appropriate value for
spring.jpa.hibernate.ddl-auto, such as validate or update, depending on the deployment strategy. 
Using spring.jpa.hibernate.ddl-auto=create-drop in production is risky because it recreates the database schema and can
delete existing data whenever the application starts or stops.


---

## Testing

**12.** `TransactionServiceTest` uses `@Mock` on `TransactionRepository` and
`@InjectMocks` on `TransactionServiceImpl`. Explain what Mockito is doing here. What is
the repository being replaced with, and what does the test actually verify? What category
of bug can this test suite catch — and what category can it not?

Mockito creates a mock version of the TransactionRepository, which replaces the real repository with a simulated 
object instead of connecting to a real database. The @InjectMocks annotation tells Mockito to inject this mock
repository into the TransactionServiceImpl instance being tested. The tests verify that the service layer correctly 
implements the business logic and interacts with the repository as expected. They can catch bugs in the service logic 
and repository interactions, but they cannot catch issues related to the actual database, such as schema 
mismatches or data integrity problems.

**13.** A teammate argues that because the service tests cover all the logic, there is no
need to write controller tests. Do you agree? Describe one specific type of bug that a
controller-level test (using `MockMvc`) would catch that the service tests in this project
would miss entirely.

I do not agree with the teammate's argument. Controller tests are important because they verify the behavior of the 
API endpoints, including request mapping, input validation, and response formatting. For example, a controller test 
using MockMvc could catch a bug where the endpoint does not correctly handle invalid input, such as a missing required 
field or an invalid date format. This type of issue would not be caught by service tests because they focus only on
the business logic and not the HTTP layer.

**14.** Looking at the tests you wrote in `TransactionCandidateTest.java`: what was the
first test you wrote, and why did you choose to start there? What does the order in which
you wrote tests tell you about how you approached the problem?

The first test I wrote was for the BudgetCalculator to verify that it correctly handles an empty transaction list.
I chose to start there because it is a simple edge case that establishes the expected behavior of the method. 
Starting with this test allowed me to verify the basic functionality before moving on to more complex scenarios. 
The order in which I wrote the tests shows that I approached the problem incrementally, validating simple cases 
first and then adding tests for more complex logic.

---

## AI & Modern Engineering

**15.** Describe how you used AI tools during this project. For at least two specific
examples: what did you prompt the tool with, what did it return, and what did you change
or reject? Identify one place where the AI output was immediately trustworthy and one
place where it required meaningful scrutiny before you used it.

I used AI mainly to discuss approaches and verify my understanding rather than to directly write the solution. 
For example, I asked how to implement the budget calculation by grouping transactions by category and summing the amounts,
and it suggested using a Map and Java Streams. I also asked for ideas on meaningful test cases and used those ideas 
after comparing them with the project requirements. The suggestions about grouping and aggregation were immediately useful,
but I did not use every recommendation directly. I reviewed the existing code, rejected suggestions that did not fit 
the project structure, and adapted the rest before implementing the final solution.
