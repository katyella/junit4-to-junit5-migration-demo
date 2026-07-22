# JUnit 4 to JUnit 5 Migration Demo

This repo accompanies the article at https://katyella.com/blog/junit-4-to-junit-5-migration/

You are on the `junit5` branch: the finished state, hand-migrated to JUnit 5 (Jupiter) the way a careful engineer would do it. The runners, rules, and JUnit 4 annotations are gone, `junit-vintage-engine` is deliberately absent, and Mockito runs through `MockitoExtension`. To see the starting point and the full migration mapping table, switch to `main`.

The pom pins `junit-jupiter` 5.13.4, the final JUnit 5 feature line. JUnit 6 (junit-jupiter 6.1.2 at the time of writing) is the current major release; it targets the same Jupiter API migrated to here, unifies the Platform/Jupiter/Vintage version numbers, and raises the minimum runtime to Java 17. Projects already on Java 17 or newer can land on 6.x directly with the same migration steps.

## Branches

| Branch | Contents |
| --- | --- |
| `main` | The starting point: JUnit 4.13.2, Mockito 4.x, JUnit 4 runners and rules |
| `junit5` | The same suite hand-migrated to JUnit 5 (Jupiter), the way a careful engineer would do it |
| `openrewrite` | The raw output of the OpenRewrite JUnit 4 to 5 recipe, unedited, so you can see what automation gets right and what it leaves behind. This branch does not compile by design; see RECIPE-RESULTS.md on that branch before running it |

Diff any two branches on GitHub with the compare URL pattern:

```
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/main...junit5
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/main...openrewrite
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/openrewrite...junit5
```

The last one is the most interesting: it shows the manual cleanup still needed after the automated recipe runs.

## Quickstart

Requires JDK 21 and Maven 3.9 or newer.

```bash
git clone https://github.com/katyella/junit4-to-junit5-migration-demo.git
cd junit4-to-junit5-migration-demo
git checkout junit5
mvn clean test
```

Expected result: `Tests run: 22, Failures: 0, Errors: 0, Skipped: 1`, the same counts as `main`. The skipped test is a deliberately `@Disabled` test.

## Where each JUnit 5 replacement lives

| JUnit 5 pattern | Test class |
| --- | --- |
| `@BeforeAll` / `@AfterAll` | `InvoiceCalculatorTest` |
| `@BeforeEach` / `@AfterEach` | `InvoiceCalculatorTest`, `ReportArchiverTest` |
| `@Disabled` with a reason string | `InvoiceCalculatorTest` |
| `assertThrows`, including message assertions on the returned exception | `InvoiceCalculatorTest`, `PaymentProcessorTest`, `ReportArchiverTest` |
| `assertTimeout` | `ReportArchiverTest` |
| `@ParameterizedTest` with `@CsvSource` | `InvoiceCalculatorDiscountTest` |
| `@ExtendWith(MockitoExtension.class)` with `@Mock` / `@InjectMocks` | `PaymentProcessorTest` |
| `@TempDir` | `ReportArchiverTest` |
| Hamcrest `assertThat` via `org.hamcrest.MatcherAssert` | `InvoiceCalculatorTest`, `ReportArchiverTest` |
| `assertEquals` with the message as the last argument | All four test classes |

## A note on Spring

This project is plain Java on purpose, so the migration mechanics stay visible. If your codebase uses Spring, the runner story is identical in shape: `@RunWith(SpringRunner.class)` maps to `@ExtendWith(SpringExtension.class)` exactly the same way `@RunWith(MockitoJUnitRunner.class)` maps to `@ExtendWith(MockitoExtension.class)`. Spring Boot's `@SpringBootTest` already includes the extension from Spring Boot 2.1 onward.

## License

MIT, see [LICENSE](LICENSE).
