# ResourceLoader — How It Works

## Overview

`ResourceLoader` is a utility class that abstracts file loading by trying two locations in order:

1. **Classpath** (packaged resources — e.g., files under `src/test/resources/`)
2. **File system** (absolute or relative path on disk, relative to the working directory)

This dual strategy means callers do not need to know where a file physically lives — the same path string works whether the file is bundled in the classpath or sitting on disk.

---

## Classes Involved

| Class                    | Role                                                                 |
| ------------------------ | -------------------------------------------------------------------- |
| `ResourceLoader`         | Core utility — resolves a path to an `InputStream`                   |
| `JsonUtil`               | Consumes `ResourceLoader`; deserializes the stream into a Java model |
| `VendorPortalTestData`   | POJO that the JSON is mapped into                                    |
| `ValidateJsonUtil`       | Entry point / manual test driver                                     |
| `ValidateResourceLoader` | Manual test driver for `ResourceLoader` alone                        |

---

## ResourceLoader Logic (step by step)

```java
public static InputStream getResource(String path) throws Exception {
    // Step 1 — try classpath
    InputStream stream = ResourceLoader.class.getClassLoader().getResourceAsStream(path);
    if (Objects.nonNull(stream)) {
        return stream;   // found on classpath → return immediately
    }
    // Step 2 — fall back to file system
    return Files.newInputStream(Path.of(path));
}
```

### Step 1 — Classpath lookup

`getClassLoader().getResourceAsStream(path)` searches the JVM classpath for the given path.

During a Maven build or IDE run, `src/test/resources/` is on the test classpath, so its contents are available without any prefix:

```
src/test/resources/test-data/vendorportal/john.json
                   ↑ stripped by Maven
→ classpath path:  test-data/vendorportal/john.json   ✔
```

> **Important:** Always use **forward slashes** (`/`) in the path string. `getResourceAsStream` treats paths as URI-like strings — backslashes (`\`) are not portable and will cause the lookup to return `null` on some JVMs.

### Step 2 — File system fallback

If the classpath lookup returns `null`, `Files.newInputStream(Path.of(path))` is called. The path is resolved relative to the **working directory** of the JVM process (the project root when launched from VS Code or Maven).

This fallback is useful for files that are intentionally kept outside the classpath (e.g., generated reports, external config files).

---

## JsonUtil — Wiring ResourceLoader to Jackson

```java
public static VendorPortalTestData getTestData(String path) {
    try (InputStream stream = ResourceLoader.getResource(path)) {
        return objectMapper.readValue(stream, VendorPortalTestData.class);
    } catch (Exception e) {
        log.error("Error reading test data from path: " + path, e);
    }
    return null;   // ← any failure silently returns null
}
```

Key points:
- Uses a **try-with-resources** block so the `InputStream` is always closed.
- Any exception (file not found, malformed JSON, unknown JSON field) is caught and logged, and `null` is returned. Callers must null-check the result or a `NullPointerException` will occur.
- `ObjectMapper` requires JSON field names to **exactly match** the Java field names of `VendorPortalTestData` (case-sensitive). Mismatches cause an `UnrecognizedPropertyException`.

---

## Flow Diagram — How JSON Data Is Read

```
┌─────────────────────────────────────────────────────────┐
│                    Caller (e.g. test or main)            │
│                                                         │
│   JsonUtil.getTestData("test-data/vendorportal/john.json")│
└───────────────────────────┬─────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                       JsonUtil                          │
│                                                         │
│  1. Calls ResourceLoader.getResource(path)              │
│  2. Passes the InputStream to ObjectMapper              │
│  3. Returns the mapped VendorPortalTestData object      │
│  4. On any error → logs it and returns null             │
└───────────────────────────┬─────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                     ResourceLoader                      │
│                                                         │
│  Receives:  "test-data/vendorportal/john.json"          │
│                                                         │
│  ┌──────────────────────────────────────────────────┐   │
│  │ Step 1: ClassLoader.getResourceAsStream(path)    │   │
│  │                                                  │   │
│  │  Looks inside the classpath (src/test/resources/)│   │
│  │       test-data/                                 │   │
│  │         └── vendorportal/                        │   │
│  │               └── john.json  ◄── searched here   │   │
│  │                                                  │   │
│  │  Found? ──YES──► InputStream returned ✔          │   │
│  │  Found? ──NO ──► null returned, go to Step 2     │   │
│  └──────────────────────────────────────────────────┘   │
│                          │                              │
│                    (only if null)                       │
│                          ▼                              │
│  ┌──────────────────────────────────────────────────┐   │
│  │ Step 2: Files.newInputStream(Path.of(path))      │   │
│  │                                                  │   │
│  │  Looks on the file system relative to the        │   │
│  │  working directory (project root)                │   │
│  │                                                  │   │
│  │  Found? ──YES──► InputStream returned ✔          │   │
│  │  Found? ──NO ──► throws IOException ✘            │   │
│  └──────────────────────────────────────────────────┘   │
└───────────────────────────┬─────────────────────────────┘
                            │
                    InputStream (or exception)
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│              Jackson ObjectMapper                       │
│                                                         │
│  objectMapper.readValue(stream, VendorPortalTestData)   │
│                                                         │
│  Reads the JSON and maps each key to a Java field:      │
│                                                         │
│   john.json                  VendorPortalTestData       │
│  ┌──────────────────┐       ┌──────────────────────┐   │
│  │ "username"       │──────►│ username             │   │
│  │ "password"       │──────►│ password             │   │
│  │ "monthlyEarning" │──────►│ monthlyEarning       │   │
│  │ "annualEarning"  │──────►│ annualEarning        │   │
│  │ "profitMargin"   │──────►│ profitMargin         │   │
│  │ "availableInv.." │──────►│ availableInventory   │   │
│  │ "orderHistory.." │──────►│ orderHistorySearch.. │   │
│  │ "expectedSearch" │──────►│ expectedSearchRes..  │   │
│  └──────────────────┘       └──────────────────────┘   │
│                                                         │
│  Keys match? ──YES──► VendorPortalTestData returned ✔  │
│  Keys match? ──NO ──► UnrecognizedPropertyException ✘  │
└───────────────────────────┬─────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────┐
│                    Back in Caller                       │
│                                                         │
│  VendorPortalTestData testData = JsonUtil.getTestData() │
│  testData.getAnnualEarning()  →  "$34,485"             │
└─────────────────────────────────────────────────────────┘
```

---

## JSON ↔ Java Field Mapping Requirements

The JSON keys must match `VendorPortalTestData` field names exactly:

| JSON key (correct)           | Java field                   |
| ---------------------------- | ---------------------------- |
| `username`                   | `username`                   |
| `password`                   | `password`                   |
| `monthlyEarning`             | `monthlyEarning`             |
| `annualEarning`              | `annualEarning`              |
| `profitMargin`               | `profitMargin`               |
| `availableInventory`         | `availableInventory`         |
| `orderHistorySearchKeyword`  | `orderHistorySearchKeyword`  |
| `expectedSearchResultsCount` | `expectedSearchResultsCount` |

---

## Test Data File Location

```
src/
└── test/
    └── resources/              ← root of test classpath
        └── test-data/
            └── vendorportal/
                ├── john.json
                ├── mike.json
                └── sam.json
```

Classpath path used in code: `"test-data/vendorportal/john.json"`

---

## Common Failure Modes

| Symptom                                                 | Root cause                                                                                           |
| ------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| `NullPointerException` on the result of `getTestData()` | `ResourceLoader` threw an exception (file not found or JSON parse error); `JsonUtil` returned `null` |
| File not found                                          | Wrong path, or backslash used instead of forward slash                                               |
| `UnrecognizedPropertyException`                         | JSON field name doesn't match the Java model field name                                              |
| `NullPointerException` inside `getResourceAsStream`     | Should not happen — `getResourceAsStream` returns `null`, not an exception, when not found           |
