# EXPLANATION — Bookstore API, class by class

A guided tour for someone new to Java and Spring Boot. Read it top to bottom once;
afterwards it works as a reference. Nothing here assumes you already know AliceMVC.

---

## Part 0 — A 5-minute Spring Boot primer

Spring Boot apps are built from small classes that each have one job. You write the
class, put an **annotation** on it (a `@Word` tag), and Spring wires everything
together for you at startup. The pieces you'll meet:

- **Entity** (`@Entity`) — a Java class that maps to one database table. Each field
  is a column. Example: `Book` ↔ the `books` table.
- **Repository** (`extends JpaRepository`) — an interface that gives you database
  operations (`save`, `findById`, `findAll`, `delete`) for one entity. You don't
  write the code; Spring generates it. You can *add* query methods just by naming
  them, e.g. `existsByIsbn(String isbn)`.
- **Service** (`@Service`) — where business logic lives (rules, validation,
  calculations). Controllers call services; services call repositories.
- **Controller** (`@RestController`) — receives HTTP requests (GET/POST/...),
  calls a service, and returns the HTTP response.
- **DTO** (Data Transfer Object) — a plain class/record describing the *shape* of
  data going in or out over HTTP, kept separate from the entity so you don't leak
  internal fields.

**Dependency injection (DI):** you never write `new SomeService()`. Instead you list
what a class needs in its **constructor**, and Spring hands you the ready-made object.
That's why almost every class here has a constructor that takes its collaborators.

**Generics:** the `<T, ID>` you see (e.g. `JpaRepository<Book, Long>`) are type
placeholders. `T` = the entity type, `ID` = the type of its primary key (`Long` here).

**What AliceMVC adds:** normally you'd hand-write all six CRUD endpoints in every
controller. AliceMVC gives you a base controller and base service that already
contain them. You extend the base, point it at your entity, and you get a full REST
API — then override only the bits you want to change.

---

## Part 1 — The request lifecycle (how one call flows)

When a client calls `POST /api/v1/books`, this happens in order:

1. **`JwtAuthenticationFilter`** reads the `Authorization: Bearer ...` header,
   validates the token, and records "who you are" + your roles.
2. **`AliceController.create()`** (inherited) runs. It first checks
   **`@AlicePermission`** — are you allowed to CREATE here? If not → `403`.
3. The controller calls **`BookService.create()`** (inherited from `AliceService`).
4. The service maps your JSON into a `Book` (via the **mapper** or directly).
5. **`beforeCreate` hook** runs — your code: enrich, validate, or cancel.
6. The **repository** saves the row.
7. **`afterCreate` hook** runs — your code: log, notify, follow-up work.
8. An **`AliceCrudEvent`** is published; any `@EventListener` reacts.
9. The **`ResponseFactory`** wraps the result in the standard JSON envelope and
   returns `201 Created`.

Every CRUD operation follows this same shape (with update/delete hooks in place of
create ones). Your job is only steps 5–8 when you need them.

---

## Part 2 — Every class, explained

### The foundation

**`BookstoreApplication`** — the entry point (`main` method). Three annotations:
`@SpringBootApplication` (start a web app + scan this package for components),
`@EnableAliceMVC` (turn the framework on), `@EnableJpaAuditing` (auto-fill
created/updated timestamps).

**`common/BaseEntity`** — a parent class every entity extends. It holds the shared
`id`, `createdAt`, `updatedAt`. `@MappedSuperclass` means "these columns belong to
the child tables, there is no `base_entity` table." It also `implements
Identifiable<Long>` (an AliceMVC interface that just promises a `getId()`); this is
how the framework can stamp the entity's id onto events and hook contexts.

---

### Security layer (`security/`, `config/SecurityConfig`)

This is plain Spring Security + JWT. It answers one question: *are you a valid,
logged-in user?* It does **not** decide what you may do — that's AliceMVC's job.

**`Role`** — an `enum` listing `MEMBER`, `LIBRARIAN`, `ADMIN`. These strings are what
`@AlicePermission` checks against.

**`User`** — an entity for accounts: `username`, a BCrypt-hashed `password`, and a set
of roles. `@ElementCollection` stores the roles in a small side table.

**`UserRepository`** — database access for users, plus `findByUsername` and
`existsByUsername` (Spring writes these from the method names).

**`JwtService`** — creates a signed token at login (`generateToken`) and reads it back
(`parse`). The token carries the username and roles. The secret key comes from
`application.yml`.

**`JwtAuthenticationFilter`** — runs on *every* request before the controllers. If a
valid token is present, it puts your identity and `ROLE_*` authorities into Spring's
`SecurityContextHolder`. That context is exactly what AliceMVC's permission check
reads later. A bad/expired token just leaves you anonymous.

**`SecurityConfig`** — the rules: `/auth/**`, Swagger, and the H2 console are public;
everything else needs a valid token. It's **stateless** (no server sessions — the
token is the proof each time) and installs the JWT filter.
**This is the key mental model:** *Spring Security authenticates; AliceMVC authorizes.*

**`AuthController`** — two plain endpoints, `POST /auth/register` and `POST
/auth/login`. Login checks the password and returns a token. Notice this is an
**ordinary** `@RestController` — not an AliceMVC one — proving the two styles live
together happily (see FAQ #3).

**`security/dto/AuthDtos`** — the request/response shapes for auth (records).

---

### Catalog — Category (the simplest pattern: *entity-as-DTO*)

"Entity-as-DTO" means the entity itself is also the request and response body — no
separate DTOs, no mapper. Use it for simple resources.

**`Category`** — the entity. `@SearchField(operator = LIKE)` on `name` makes it
filterable from the URL: `GET /api/v1/categories?name=fic`.

**`CategoryRepository`** — extends `JpaRepository` **and** `JpaSpecificationExecutor`.
That second one is required for `@SearchField`, the global `search` param, and any
custom specification to actually work. (Rule of thumb: if an entity is searchable or
filtered, its repository needs `JpaSpecificationExecutor`.)

**`CategoryService`** — `extends SimpleAliceService<Category, Long>`. "Simple" =
entity-as-DTO (two generics instead of five). It overrides:
- `beforeCreate` — rejects duplicate names with a `BusinessException` (→ 422).
- `applyUpdate` — **see FAQ #1**; this is the method your question was about.

**`CategoryController`** — `extends SimpleAliceController<Category, Long>`. About six
lines gives all six endpoints. `@AlicePermission` opens reads to everyone logged in
and restricts writes to LIBRARIAN/ADMIN.

---

### Catalog — Author (full DTO mode + soft delete + custom endpoint)

"Full DTO mode" means separate request/response classes and a **mapper** that
translates between them and the entity. Use it when the API shape should differ from
the table (hide fields, add computed ones, accept ids instead of nested objects).

**`Author`** — entity with a `slug` (auto-made), a `bio`, and a `deleted` flag used
for *soft delete* (we mark rows deleted instead of erasing them).

**`author/dto/AuthorDtos`** — three records:
- `CreateAuthorRequest` (what you POST, with validation),
- `UpdateAuthorRequest` (what you PUT/PATCH),
- `AuthorResponse` (what you get back — note it omits `deleted` and adds a computed
  `bookCount`).

**`AuthorMapper`** — `implements EntityMapper<Author, AuthorResponse,
CreateAuthorRequest, UpdateAuthorRequest>`. Four methods: build a response (it counts
the author's books), build an entity from a create request, apply a full update, and
apply a partial (PATCH) update copying only non-null fields. Implementing this
interface is the *only* thing that flips a service into full DTO mode.

**`AuthorService`** — `extends AliceService<Author, Long, AuthorResponse,
CreateAuthorRequest, UpdateAuthorRequest>` (five generics + the mapper). It shows
three advanced override points:
- `beforeCreate` — generates a unique URL slug from the name.
- `performDelete` — overridden to **soft delete** (set the flag, save) instead of
  removing the row.
- `getCustomSpecification` — always filters out `deleted = true`, so soft-deleted
  authors never appear in lists or searches.

**`AuthorRepository`** — `JpaRepository` + `JpaSpecificationExecutor`, plus
`existsBySlug` for the slug uniqueness check.

**`AuthorController`** — full DTO controller, **and** it adds a hand-written endpoint
`GET /{id}/books` right alongside the generated CRUD. This shows you're never boxed
in: auto-CRUD and custom routes coexist in the same class.

---

### Catalog — Book (the richest hooks)

**`Book`** — entity with two searchable fields (`title` LIKE, `isbn` EQUALS) and
`@ManyToOne` links to `Author` and `Category` (each book has one of each).

**`book/dto/BookDtos`** — `CreateBookRequest` (takes `authorId`/`categoryId`, not whole
objects), `UpdateBookRequest`, and a flattened `BookResponse` (shows `authorName` /
`categoryName` strings instead of nested objects — avoids leaking internals and
prevents JSON loops).

**`BookMapper`** — resolves `authorId`/`categoryId` into real `Author`/`Category`
entities (throwing `ResourceNotFoundException` → 404 if an id is wrong), and flattens
back out for responses.

**`BookService`** — its `beforeCreate` does three teaching things at once:
1. **enrich** — auto-generate an ISBN when none is supplied;
2. **enforce a rule** — duplicate ISBN → `BusinessException` (422);
3. **pass data forward** — `context.setAttribute(...)` stashes values that
   `afterCreate` reads back. This is how before/after hooks communicate.

**`BookController`** — full DTO controller that also overrides the **pagination
defaults** (`getDefaultPageSize`, `getMaxPageSize`, default sort field/direction),
showing per-controller tuning.

---

### Loan (standalone hook + events + disabled operations)

This module demonstrates the *other two* hook mechanisms and how to lock down
operations.

**`Loan`** — entity-as-DTO. The client sends only `{ "bookId": ... }`; everything
else (borrower, dates, title snapshot) is filled in server-side.

**`LoanRepository`** — adds `countByMemberUsernameAndReturnedFalse` for the borrowing
limit.

**`LoanPolicyHook`** — a **standalone hook**: a `@Component` that `implements
CrudHook<Loan, Long>`. All the borrowing *policy* lives here, completely separate from
`LoanService`. `beforeCreate` identifies the borrower from the security context,
checks the book exists and is in stock, enforces a 3-loan limit, and stamps the dates;
`afterCreate` decrements the book's stock. This is the pattern for cross-cutting rules
you don't want cluttering the service.

**`LoanEventListener`** — the **third** hook mechanism: a `@Component` with an
`@EventListener` method that reacts to the `AliceCrudEvent` the framework publishes
after every operation. Fully decoupled — it never imports the service or controller.
Here it "schedules a reminder" when a loan is created.

**`LoanService`** — `SimpleAliceService<Loan, Long>` plus a custom `returnLoan(...)`
method (returns the book, bumps stock back up) backing the custom endpoint.

**`LoanController`** — two new ideas:
- `@DisableOperation({UPDATE, PARTIAL_UPDATE, DELETE})` — loans are an immutable
  ledger, so those endpoints return `405 Method Not Allowed`.
- a custom `POST /{id}/return` endpoint for the real-world action.

---

### Order (THE update-hooks showcase)

Where Book and Author show *create* hooks, **Order** is built to show *update*
hooks. An order's whole life is a series of status changes
(`PENDING → PAID → SHIPPED → DELIVERED`, or `→ CANCELLED`), so it naturally
exercises the entire update family.

**`OrderStatus`** — the five lifecycle states (an `enum`).

**`Order`** — entity-as-DTO. Most fields are set once at creation; only `status`
changes afterwards. Two things to notice:
- There are **no `@NotNull` annotations** on the entity. A PATCH body is often just
  `{"status":"PAID"}` — almost empty — and PUT is validated with `@Valid`, so
  required-field constraints would reject those calls. Required checks live in
  `beforeCreate` instead.
- A `@Transient OrderStatus previousStatus` field holds the status *before* an update
  is applied. `@Transient` means it's a working value, never stored in the table.

**`OrderRepository`** — standard repo (+ `JpaSpecificationExecutor` for the
`@SearchField` on `status` / `customerUsername`).

**`OrderService`** — the important file. It defines a **state machine** (`ALLOWED`:
which statuses each status may transition to) and wires it through the hooks:
- `applyUpdate` / `applyPartialUpdate` — these run *before* the before-hook, while the
  entity still holds its old values, so they record `previousStatus` and then apply
  the new status. (PUT and PATCH respectively.)
- `beforeUpdate` / `beforePartialUpdate` — both call one helper that checks
  `previousStatus → status` against the state machine. An illegal jump (e.g.
  `PAID → DELIVERED`) calls `context.cancel(...)` → `422`, and nothing is saved. A
  legal `→ PAID` also checks there's enough stock. The validated transition is stashed
  with `context.setAttribute("from"/"to", ...)`.
- `afterUpdate` / `afterPartialUpdate` — both call one helper that reads those
  attributes and performs side effects: reserve stock on `PAID`, return stock on
  `CANCELLED`, "notify" on `SHIPPED`, complete on `DELIVERED`.
- `beforeDelete` — blocks deleting an order that isn't `PENDING`/`CANCELLED`
  (`context.cancel` → 422). `afterDelete` logs.

This is the canonical reference for **FAQ #2** — read `OrderService` top to bottom and
you've seen every update-family hook used the way you'd use them in production.

**`OrderController`** — entity-as-DTO controller. Customers create/read; staff
(`LIBRARIAN`/`ADMIN`) drive the lifecycle via PATCH; only `ADMIN` may delete.

---

### Wiring (`config/`)

**`DataSeeder`** — a `CommandLineRunner` (runs once at startup) that creates the three
demo users and a small catalog so the API is usable immediately.

**`SecurityConfig`** — covered above.

---

## Part 3 — Your four questions, as worked examples

### FAQ #1 — what that `applyUpdate` comment means

Create and update behave differently in **entity-as-DTO** mode:

- **Create** uses your posted body *directly* as the new row → works with no override.
- **Update** first loads the *existing* row from the DB, then must copy your changes
  onto it. That copy step is the mapper's job — and entity-as-DTO mode has **no
  mapper**, so by default nothing is copied and your edits are silently ignored.

Overriding `applyUpdate` supplies that copy step yourself:

```java
@Override
protected void applyUpdate(Category request, Category entity) {
    entity.setName(request.getName());          // copy editable fields
    entity.setDescription(request.getDescription());
}
```

In **full DTO mode** (Author, Book) the mapper already implements `applyUpdate`, so you
don't override it there. This override is only needed in entity-as-DTO mode.

### FAQ #2 — update hooks (like before/after create)

Yes. Every operation has matching hooks. Override only the ones you need:

```java
@Override
protected void beforeUpdate(HookContext<Category, Long> context) {
    Category incoming = context.getEntity();
    // validate, enrich, or block:
    if (incoming.getName() != null && incoming.getName().isBlank()) {
        throw new BusinessException("Name cannot be blank");
    }
    context.setAttribute("editedAt", java.time.LocalDateTime.now()); // pass to afterUpdate
}

@Override
protected void afterUpdate(HookContext<Category, Long> context) {
    var when = context.getAttribute("editedAt");
    // log, notify, sync...
}

@Override
protected void beforeDelete(HookContext<Category, Long> context) {
    // cancel a delete based on a rule:
    context.cancel("Categories with books cannot be deleted"); // -> 422, nothing is saved
}
```

Full list available to override (service or standalone `CrudHook`):
`beforeCreate`/`afterCreate`, `beforeUpdate`/`afterUpdate`,
`beforePartialUpdate`/`afterPartialUpdate`, `beforeDelete`/`afterDelete`.

### FAQ #3 — mixing AliceMVC with plain Spring controllers

You don't have to use AliceMVC everywhere. An Alice controller is just a Spring bean,
so a normal controller sits right next to it. (`AuthController` in this project already
is one.) Example of a plain endpoint with its own service:

```java
@Service
public class ReportService {
    private final BookRepository books;
    public ReportService(BookRepository books) { this.books = books; }
    public long totalTitles() { return books.count(); }
}

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {                 // NOT extending AliceController
    private final ReportService reports;
    public ReportController(ReportService reports) { this.reports = reports; }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of("totalTitles", reports.totalTitles());
    }
}
```

Bonus: AliceMVC's global exception handler and response envelope are app-wide, so even
this plain controller benefits from consistent error handling.

### FAQ #4 — DTOs that aren't records, and Lombok

`R`/`C`/`U` can be any class with getters/setters — records are just convenient.
With Lombok, `@Data` generates the getters/setters/constructors for you:

```java
// build.gradle/pom: add org.projectlombok:lombok
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAuthorRequest {
    @NotBlank private String fullName;   // validation works exactly the same
    private String bio;
}
```

Your mapper then uses the generated getters/setters:

```java
@Override
public Author fromCreateRequest(CreateAuthorRequest req) {
    Author a = new Author();
    a.setFullName(req.getFullName());   // Lombok-generated getter
    a.setBio(req.getBio());
    return a;
}
```

Records vs Lombok class is purely your preference — the framework treats them
identically. (Records are immutable, which is great for requests; Lombok classes are
handy if you want mutability or extra behaviour.)

---

## Part 4 — Quick reference

### Hooks (override what you need)

| Operation | Before | After | Where |
|---|---|---|---|
| Create | `beforeCreate` | `afterCreate` | service override **or** `CrudHook` |
| Update (PUT) | `beforeUpdate` | `afterUpdate` | same |
| Partial (PATCH) | `beforePartialUpdate` | `afterPartialUpdate` | same |
| Delete | `beforeDelete` | `afterDelete` | same |

`HookContext` gives you: `getEntity()`, `setAttribute/getAttribute` (pass data
before→after), and `cancel(reason)` (abort the operation → 422).

### Three ways to hook in

1. **Inline** — override `beforeCreate` etc. in your service. Best for that entity's
   own logic. (Category, Author, Book.)
2. **Standalone `CrudHook` bean** — a separate `@Component` targeting an entity. Best
   for cross-cutting rules kept out of the service. (LoanPolicyHook.)
3. **`@EventListener` on `AliceCrudEvent`** — fully decoupled reaction after the fact.
   Best for notifications/sync. (LoanEventListener.)

### Exceptions → HTTP status (handled globally)

| Throw this | Client gets |
|---|---|
| `BusinessException` | 422 Unprocessable Entity |
| `context.cancel(...)` (HookCancellation) | 422 |
| `ResourceNotFoundException` | 404 Not Found |
| `@DisableOperation` hit | 405 Method Not Allowed |
| `@AlicePermission` denied | 403 Forbidden |
| `@Valid` validation fails | 400 Bad Request (with field errors) |

### `@AlicePermission` cheat sheet

```java
@AlicePermission(
    list          = {"MEMBER","LIBRARIAN","ADMIN"},  // who can GET the list
    retrieve      = {"MEMBER","LIBRARIAN","ADMIN"},  // who can GET /{id}
    create        = {"LIBRARIAN","ADMIN"},           // who can POST
    update        = {"LIBRARIAN","ADMIN"},           // who can PUT
    partialUpdate = {"LIBRARIAN","ADMIN"},           // who can PATCH
    delete        = {"ADMIN"},                        // who can DELETE
    matchAll      = false   // false = needs ANY listed role; true = needs ALL
)
```
An empty/omitted operation = open to everyone. `"ADMIN"` matches the granted authority
`ROLE_ADMIN` automatically.

### Which base class do I extend?

- Simple resource, entity = body → `SimpleAliceService<E, Id>` +
  `SimpleAliceController<E, Id>`.
- Need separate request/response shapes → write an `EntityMapper`, then
  `AliceService<E, Id, Resp, Create, Update>` + `AliceController<E, Id, Resp, Create,
  Update>`.
- Need something totally custom → don't extend Alice at all; write a plain
  `@RestController` (FAQ #3).
