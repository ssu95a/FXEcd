# FXEcd — ECD-003 to ECD-006 release gate

## Scope and invariants

- Java 8 and legacy JInvFore; no Fore25 migration.
- Preserve agreed SQL, server procedure ABI, XML elements, codes and serialization shape.
- Preserve IEcdProvider / IParametersPane signatures and deployment.
- No changes to the main branch until separately authorized.
- No production database or real banking data for smoke tests.

## ECD-003 — Domain / XML

The local editor is a single-contract editor. Reject multiple CDA nodes and duplicate
enum-keyed values within one header or part, instead of silently taking one value.
Existing writer structure and enum codes remain unchanged. Preserve boxed Boolean
accessors for owd; null becomes the pre-existing false default.

Mapped groups: agreement ID, initial ID, identifier, UUID, currency, customer,
product, portfolio, purpose, period, note, owd, purchase type, header dates/sums/
coefficients, numbered parts, part dates/sums/penalties/rates/positive overdue.

Not mapped by the existing writer: createMode, finResult, part coefficients.
Zero/default and omitted values are not all identical in memory after round-trip.
Unknown purchase codes, missing IDs and historical direct/nested rate precedence
remain unchanged. Do not invent new elements or change existing code meanings.

Arbitrary external CDA is not a lossless editable document model; unknown elements
are outside the local editor representation. A decision about supporting them is
required before claiming general round-trip compatibility.

## ECD-004 — Providers

Publish the registry only after successful discovery; retain the loader for the
application lifetime, preserve the existing directory scan, BIC filter, duplicate
last-wins policy and built-in CDA precedence. Return a read-only registry view.
Provider SPI is unchanged. External resource resolution is refused by the built-in
StAX factory; XML depending on external entities or DTDs is intentionally not
supported by that security boundary. Internal DTD acceptance, Dco parser hardening,
external provider behavior and parser limits need separate compatibility evidence.

## ECD-005 — GUI

Preserve portfolio property identity on clear. Apply the same portfolio callback
to creation and selection and ignore callbacks targeting a replaced model.
On XML import, prevent synchronous product-default callbacks from changing imported
values and clear stale labels. Reuse matching resolved metadata for restrictions.
Actual legacy LOV refresh, asynchronous callback ordering and form-close behavior
require a GUI test. No new business mapping for dateSignCalendar, createMode,
portfolio defaults or financial-result semantics.

The existing PI2I.insert SQL uses literal CDA. Prevent INSERT for other providers
in the mapping form until its business contract is confirmed. Do not edit SQL.
UPDATE/DELETE and ROWID compatibility still require an integration gate.

## ECD-006 — Verification and release

Run with the real local Java 8/corporate classpath:
```powershell
java -version
mvn clean package
```
Run ru.inversion.fxecd.FxEcdSmokeSuite.main() using the test classpath.
It invokes eight smoke mains and fails on the first unsuccessful assertion.
A link probe may be skipped if Windows does not permit link creation.

### Mandatory acceptance gates

| Gate | State at candidate creation |
|---|---|
| Previous ECD-002 build and 7 smoke probes | USER PASS on 7e8a9b5 (historical) |
| Candidate compilation / 8-probe suite | PENDING |
| GUI: create / select / clear portfolio, import a different contract, edit and export again | PENDING |
| GUI: dependent LOV restrictions and asynchronous updates | PENDING |
| Built-in CDA: success, rejection, partial batch, malformed XML, output collisions | PENDING |
| External provider JAR discovery, settings and traversal ownership | UNKNOWN |
| TaskContext exclusive transaction ownership and session requirements | UNKNOWN |
| Real DataCall / SQLDataSet close behavior and ECD_RET row multiplicity | UNKNOWN |
| Existing Oracle/PG date and portfolio mapping, server result semantics | UNKNOWN |
| Manual creation server operation | DEFERRED: not implemented server-side |
| Mapping CRUD (including provider ID and ROWID) | PENDING |
| Packaging and corporate deployment | PENDING |

An unknown transaction outcome must not be retried automatically. The form-level
guard is not a durable cross-session idempotency mechanism. Do not claim production
readiness or merge to main solely on the basis of compilation and isolated smokes.


## ECD-007D — Dedicated loading TaskContext

User-confirmed contract: every form has its own TaskContext, and each loading
operation uses a separate TaskContext. All application-created TaskContext
instances must be scoped with try-with-resources.

Both controllers now explicitly acquire a dedicated loading TaskContext in the
execution method (inside the worker for file import), then acquire LoadContext
as the second resource. Close order: LoadContext, TaskContext. LoadContext
borrows a non-null context and never creates or closes one. Passing null to
its constructor is no longer supported; no provider SPI signatures change.
The existing autoCommit=false gate, per-contract commit/rollback policy and
same-session ECD_RET read are retained.

Implementation does not by itself prove that the configured connection provider
returns independent physical database sessions or that the new session inherits
the required business/session settings. Verify those in the real environment.

User evidence before this change: ECD-007A 10/10, ECD-007B 11/14,
ECD-007C 15/15. Re-run import after switching to a dedicated context.
Full build and runtime verification of this change remain PENDING.


## ECD-007D follow-up — Manual save execution

Manual save uses JInvParallelAction. onOK captures XML and parameters on the FX
thread, returns false, and keeps the editor open while the worker runs. The
worker acquires its own TaskContext and LoadContext using try-with-resources.
A prepared AgrProvider carries the existing XML document, not a mutable AgrModel.
Completion is delivered to the FX thread after WAIT, and closes with RET_OK only
after a confirmed single commit. A reentrant onOK cannot repeat the operation.
Close requests are blocked while the operation is pending; UNKNOWN blocks retry.

Legacy JInvFore binaries are not available here. The exact action completion,
stateProperty / close / exception-handler API and window-close behavior must be
verified with the installed version. Manual server execution remains DEFERRED.
The snapshot regression is included in AgrModelSmoke.
