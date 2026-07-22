# OpenRewrite JUnit 5 Migration: Raw Results

This branch contains the unedited output of the official OpenRewrite JUnit 4 to JUnit 5
migration recipe. No test source file was hand edited after the recipe ran. The single
manual touch (pom only) is documented below.

## Command run (as the article describes)

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-testing-frameworks:RELEASE \
  -Drewrite.activeRecipes=org.openrewrite.java.testing.junit5.JUnit5BestPractices
```

## What actually happened: RELEASE crashes on this codebase

The plugin resolved to `rewrite-maven-plugin:6.44.0` and `RELEASE` resolved to
`rewrite-testing-frameworks:3.42.1`. The run did not complete. It aborted with an
internal recipe error and wrote no changes:

```
Error while visiting src/test/java/com/katyella/demo/PaymentProcessorTest.java:
java.lang.IllegalArgumentException: Expected a template that would generate exactly
one statement to replace one statement, but generated 0. Template:
BigDecimal x = __P__.<java.math.BigDecimal>/*__p2__*/p();
Statement:
processor.charge("tok-visa-2", new BigDecimal("9000.00"))
  at org.openrewrite.java.testing.junit5.AssertThrowsOnLastStatement
```

The crash is in `AssertThrowsOnLastStatement` (part of the `JUnit5BestPractices`
aggregate), triggered while converting the `@Test(expected = ...)` test whose last
statement passes a `new BigDecimal(...)` argument. The recipe tries to hoist that
argument into a local variable and its internal JavaTemplate produces zero statements.

Version bisect on this codebase (same command, only the version pinned):

| rewrite-testing-frameworks | Result |
|---|---|
| 3.42.1 (RELEASE) | crash |
| 3.41.0 | crash |
| 3.30.4 | crash |
| 3.15.0 | crash |
| 3.8.0 | crash |
| 3.3.0 | crash |
| 3.2.0 | completes |
| 3.0.0 | completes |
| 2.23.1 | completes |

The crash exists in every tested version from 3.3.0 through the current release.

## Command that produced the output in this branch

The newest version that completes, `3.2.0`, was pinned. Everything else is identical
to the article command:

```bash
mvn -B org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-testing-frameworks:3.2.0 \
  -Drewrite.activeRecipes=org.openrewrite.java.testing.junit5.JUnit5BestPractices
```

Plugin: `rewrite-maven-plugin:6.44.0`. Build result: SUCCESS. OpenRewrite's own
"estimate time saved": 2h 50m.

## Diff stats (recipe output only, before the one manual pom touch)

```
 pom.xml                                            | 24 ++++++---
 src/test/.../InvoiceCalculatorDiscountTest.java    | 25 ++++-----
 src/test/.../InvoiceCalculatorTest.java            | 62 +++++++++++-----------
 src/test/.../PaymentProcessorTest.java             | 36 ++++++-------
 src/test/.../ReportArchiverTest.java               | 62 +++++++++++-----------
 5 files changed, 108 insertions(+), 101 deletions(-)
```

## What the recipe changed

**pom.xml**
- Removed `junit:junit:4.13.2`
- Added `org.hamcrest:hamcrest-junit:2.0.0.0` (with a junit exclusion)
- Added `org.mockito:mockito-junit-jupiter:4.11.0`
- Did NOT add any `org.junit.jupiter` artifact (see "Manual touch" below)
- Left `hamcrest-core:1.3` untouched

**InvoiceCalculatorTest.java**
- All lifecycle annotations migrated: `@BeforeClass/@AfterClass/@Before/@After` to `@BeforeAll/@AfterAll/@BeforeEach/@AfterEach`
- `@Test(expected = ...)` converted to `assertThrows`
- `@Ignore("...")` converted to `@Disabled("...")`
- `org.junit.Assert.assertThat` retargeted to `org.hamcrest.MatcherAssert.assertThat`
- Assertion message arguments moved from first to last position
- Class and methods made package private (`TestsShouldNotBePublic`)

**PaymentProcessorTest.java**
- `@RunWith(MockitoJUnitRunner.class)` converted to `@ExtendWith(MockitoExtension.class)`
- `@Test(expected = PaymentDeclinedException.class)` converted to `assertThrows`, with the Mockito `when(...)` stub correctly kept outside the lambda (but with odd indentation and a stray blank line inside the lambda)
- Assertion messages moved to last position; class and methods made package private
- Left untouched: both try/fail/catch expected-exception tests. The recipe does not rewrite the manual try/catch idiom to `assertThrows`; they compile and run but remain JUnit 4 style

**ReportArchiverTest.java**
- `@Rule TemporaryFolder` converted to `@TempDir File`, call sites rewritten (`tempFolder.getRoot().toPath()` became `tempFolder.toPath()`)
- `@Rule ExpectedException` converted to `assertThrows` plus a `getMessage().contains(...)` check
- `@Test(timeout = 2000)` converted to `@Timeout(value = 2000, unit = TimeUnit.MILLISECONDS)`
- Assertion messages moved to last position
- Left untouched: the class and the `@TempDir` field stayed public (the `TestsShouldNotBePublic` cleanup skipped this class)

**InvoiceCalculatorDiscountTest.java (parameterized runner): converted with a compile error**
- `@RunWith(Parameterized.class)` removed; `@Test` became `@ParameterizedTest(name = ...)` with `@MethodSource("discountCases")`
- The constructor became an `initInvoiceCalculatorDiscountTest(String, String)` method called at the top of the test
- BUG: the generated test method signature `appliesTheCorrectDiscountTier(String subtotal, String expectedTotal)` shadows the `BigDecimal` fields of the same names, so `calculator.applyVolumeDiscount(subtotal)` now passes a `String` where a `BigDecimal` is required. This does not compile.

## Manual touch after the recipe (pom only, documented)

The recipe removed `junit:junit` but added no JUnit Jupiter artifact at all, so its own
output could not compile: `org.junit.jupiter.api` (used in every migrated test) and
`org.junit.jupiter.params` (used by the parameterized conversion) were missing from the
classpath. One dependency was added by hand to make the recipe's own output compilable:

```xml
<dependency>
  <groupId>org.junit.jupiter</groupId>
  <artifactId>junit-jupiter</artifactId>
  <version>5.10.2</version>
  <scope>test</scope>
</dependency>
```

No other file was touched. In particular, the shadowing bug above was deliberately
left in place.

## Test run outcome

```bash
mvn -B clean test
```

Result: BUILD FAILURE. The build stops at test compilation with exactly one error,
introduced by the recipe's parameterized-runner conversion:

```
InvoiceCalculatorDiscountTest.java:[42,68] incompatible types:
java.lang.String cannot be converted to java.math.BigDecimal
```

Zero tests executed. Even if the types were fixed by hand, the generated assertion
compares a `String` expected value against a `BigDecimal` actual value, so the
parameterized tests would still need human attention.

Bottom line: the official recipe crashed outright in its current release (3.3.0 through
3.42.1) on an ordinary Mockito expected-exception test, and the newest version that
completes (3.2.0) migrated four of five patterns well but left the pom without a JUnit 5
dependency and produced a parameterized test that does not compile.

## Post-recipe pom touches, complete list

1. Added org.junit.jupiter:junit-jupiter:5.10.2 (test scope), because the recipe removed junit:junit without adding any Jupiter artifact, so its own output could not compile.
2. Bumped maven-surefire-plugin from 3.2.5 to 3.5.6 to match the main branch, which updated after this branch was generated. The recipe does not touch surefire.

No test source file was hand-edited on this branch.
