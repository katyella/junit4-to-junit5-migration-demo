# JUnit 4 to JUnit 5 Migration Demo

This repo accompanies the article at https://katyella.com/blog/junit-4-to-junit-5-migration/

It is a small, realistic Maven project whose test suite deliberately uses every JUnit 4 pattern the article's migration mapping table covers. You learn the migration by diffing branches, not by reading prose.

## Branches

| Branch | Contents |
| --- | --- |
| `main` | The starting point: JUnit 4.13.2, Mockito 4.x, JUnit 4 runners and rules |
| `junit5` | The same suite hand-migrated to JUnit 5 (Jupiter), the way a careful engineer would do it |
| `openrewrite` | The raw output of the OpenRewrite JUnit 4 to 5 recipe, unedited, so you can see what automation gets right and what it leaves behind. This branch does not compile by design; see RECIPE-RESULTS.md on that branch before running it |

```mermaid
gitGraph
    commit id: "JUnit 4 baseline"
    branch openrewrite
    commit id: "raw recipe output (does not compile)"
    checkout main
    branch junit5
    commit id: "hand-migrated Jupiter suite"
```

Diff any two branches on GitHub with the compare URL pattern:

```
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/main...junit5
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/main...openrewrite
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/openrewrite...junit5
```

The last one is the most interesting: it shows the manual cleanup still needed after the automated recipe runs.

Here is what the main-to-junit5 diff looks like: six files, every change a migration change.

![GitHub compare view of the main and junit5 branches showing the migration diff](docs/compare-main-junit5.png)

## Quickstart

Requires JDK 21 and Maven 3.9 or newer.

```bash
git clone https://github.com/katyella/junit4-to-junit5-migration-demo.git
cd junit4-to-junit5-migration-demo
mvn clean test
```

Expected result: `Tests run: 22, Failures: 0, Errors: 0, Skipped: 1`. The skipped test is a deliberately `@Ignore`d test.

## What is in here

Three production classes, chosen so the tests need different JUnit 4 machinery:

| Class | Purpose | Why it is here |
| --- | --- | --- |
| `InvoiceCalculator` | Pure invoice math with tiered discounts | Edge cases and boundaries, ideal for parameterized tests |
| `ReportArchiver` | Writes and reads plain-text reports on disk | Needs temp directories, so `TemporaryFolder` is natural |
| `PaymentProcessor` | Charges cards through a `PaymentGateway`, records to an `AuditLog` | Two collaborator interfaces, so mocking is natural |

## Where each JUnit 4 pattern lives

| JUnit 4 pattern | Test class |
| --- | --- |
| `@BeforeClass` / `@AfterClass` | `InvoiceCalculatorTest` |
| `@Before` / `@After` | `InvoiceCalculatorTest`, `ReportArchiverTest` |
| `@Ignore` with a reason string | `InvoiceCalculatorTest` |
| `@Test(expected = ...)` | `InvoiceCalculatorTest`, `PaymentProcessorTest` |
| `@Test(timeout = ...)` | `ReportArchiverTest` |
| `@RunWith(Parameterized.class)` with `@Parameters` | `InvoiceCalculatorDiscountTest` |
| `@RunWith(MockitoJUnitRunner.class)` with `@Mock` / `@InjectMocks` | `PaymentProcessorTest` |
| `@Rule ExpectedException` with a message assertion | `ReportArchiverTest` |
| `@Rule TemporaryFolder` | `ReportArchiverTest` |
| Hamcrest `assertThat` | `InvoiceCalculatorTest`, `ReportArchiverTest` |
| `assertEquals` with message-first argument order | All four test classes |

## Pinned versions

Versions on the `main` branch. The `junit5` branch moves the whole test stack, which is itself part of the migration lesson: junit-jupiter 5.13.4 replaces junit 4.13.2, mockito-core jumps to 5.18.0 (plus mockito-junit-jupiter), hamcrest-core 1.3 becomes hamcrest 3.0, and the byte-buddy pins are dropped because Mockito 5 manages its own. The `openrewrite` branch keeps main's versions except where the recipe or its one documented pom touch changed them. Java and the build plugins stay the same on every branch.

| Component | Version |
| --- | --- |
| Java | 21 |
| JUnit | 4.13.2 |
| hamcrest-core | 1.3 |
| mockito-core | 4.11.0 |
| byte-buddy / byte-buddy-agent | 1.14.18 |
| maven-compiler-plugin | 3.13.0 |
| maven-surefire-plugin | 3.5.6 |

## A note on Spring

This project is plain Java on purpose, so the migration mechanics stay visible. If your codebase uses Spring, the runner story is identical in shape: `@RunWith(SpringRunner.class)` maps to `@ExtendWith(SpringExtension.class)` exactly the same way `@RunWith(MockitoJUnitRunner.class)` maps to `@ExtendWith(MockitoExtension.class)`. Spring Boot's `@SpringBootTest` already includes the extension from Spring Boot 2.1 onward.

## License

MIT, see [LICENSE](LICENSE).
