# JUnit 4 to JUnit 5 Migration Demo

This repo accompanies the article at https://katyella.com/blog/junit-4-to-junit-5-migration/

You are on the `openrewrite` branch: the raw, unedited output of OpenRewrite's `JUnit5BestPractices` recipe, run with `rewrite-testing-frameworks` 3.2.0, the newest release that completes on this codebase (every release from 3.3.0 through 3.42.1 crashes; see below). No test source file was hand edited after the recipe ran. The single manual touch, a pom-only dependency addition the recipe's own output required to be compilable at all, is documented in [RECIPE-RESULTS.md](RECIPE-RESULTS.md).

## This branch does not build, on purpose

```bash
mvn clean test
```

on this branch fails at test compilation with exactly one error, introduced by the recipe's parameterized-runner conversion:

```
InvoiceCalculatorDiscountTest.java:[42,68] incompatible types:
java.lang.String cannot be converted to java.math.BigDecimal
```

That failure is the expected result and the point of the branch: it shows exactly what the automated recipe leaves behind for a human. The bug was deliberately left in place. [RECIPE-RESULTS.md](RECIPE-RESULTS.md) has the full account: the `AssertThrowsOnLastStatement` crash in every recipe release from 3.3.0 through the current 3.42.1, the version bisect, what 3.2.0 migrated correctly (most of it), the missing Jupiter dependency, and the compile error above.

For a green build, switch branches: `main` (the JUnit 4 starting point) and `junit5` (the hand-migrated finished state) both produce `Tests run: 22, Failures: 0, Errors: 0, Skipped: 1`. CI runs on those branches and deliberately skips this one.

## Branches

| Branch | Contents |
| --- | --- |
| `main` | The starting point: JUnit 4.13.2, Mockito 4.x, JUnit 4 runners and rules |
| `junit5` | The same suite hand-migrated to JUnit 5 (Jupiter), the way a careful engineer would do it |
| `openrewrite` | This branch: the raw output of the OpenRewrite JUnit 4 to 5 recipe, unedited, so you can see what automation gets right and what it leaves behind |

Diff any two branches on GitHub with the compare URL pattern:

```
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/main...junit5
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/main...openrewrite
https://github.com/katyella/junit4-to-junit5-migration-demo/compare/openrewrite...junit5
```

The last one is the most interesting: it shows the manual cleanup still needed after the automated recipe runs.

## What the recipe got right on this codebase

Run against the `main` branch, `rewrite-testing-frameworks` 3.2.0 correctly migrated the lifecycle annotations, `@Ignore`, `@Test(expected = ...)` and `@Test(timeout = ...)`, the `MockitoJUnitRunner` runner, both rules (`TemporaryFolder`, `ExpectedException`), Hamcrest `assertThat` retargeting, and the assertion-message argument reordering. It fell short in two places: it removed `junit:junit` from the pom without adding any JUnit Jupiter artifact, and its `Parameterized` runner conversion introduced the compile error above. Full details, including the exact commands, are in [RECIPE-RESULTS.md](RECIPE-RESULTS.md).

## A note on Spring

This project is plain Java on purpose, so the migration mechanics stay visible. If your codebase uses Spring, the runner story is identical in shape: `@RunWith(SpringRunner.class)` maps to `@ExtendWith(SpringExtension.class)` exactly the same way `@RunWith(MockitoJUnitRunner.class)` maps to `@ExtendWith(MockitoExtension.class)`. Spring Boot's `@SpringBootTest` already includes the extension from Spring Boot 2.1 onward.

## License

MIT, see [LICENSE](LICENSE).
