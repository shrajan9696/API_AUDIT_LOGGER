# Spring Boot Filter & Interceptor — Complete Flow Diagrams

---

## 1. Complete Request-Response Lifecycle

```mermaid
sequenceDiagram
    participant C as Client
    participant F as Filter (OncePerRequestFilter)
    participant DS as DispatcherServlet
    participant I as Interceptor
    participant CT as Controller

    C->>F: HTTP Request
    Note over F: 1️⃣ Wrap request & response<br/>ContentCachingRequestWrapper<br/>ContentCachingResponseWrapper

    F->>DS: chain.doFilter(wrappedReq, wrappedRes)
    DS->>I: 2️⃣ preHandle()
    Note over I: Request body cache: EMPTY<br/>Response body cache: EMPTY

    I-->>DS: return true (proceed)
    DS->>CT: 3️⃣ Invoke controller method
    Note over CT: Reads request body → cached in wrapper<br/>Writes response → cached in wrapper (NOT sent to client)

    CT-->>DS: Returns ResponseEntity
    DS->>I: 4️⃣ postHandle()
    Note over I: Request body cache: ✅ AVAILABLE<br/>Response body cache: ✅ AVAILABLE

    DS->>I: 5️⃣ afterCompletion()
    Note over I: Request body cache: ✅ AVAILABLE<br/>Response body cache: ✅ AVAILABLE

    I-->>DS: done
    DS-->>F: chain.doFilter() returns

    Note over F: 6️⃣ Read cached request body ✅<br/>Read cached response body ✅<br/>Save audit log to DB<br/>Call copyBodyToResponse()

    F-->>C: Response sent to client NOW
```

---

## 2. Execution Order — Numbered Steps

```mermaid
flowchart TD
    A["🌐 Client sends HTTP Request"] --> B

    subgraph FILTER["🔵 FILTER — OncePerRequestFilter"]
        B["1️⃣ BEFORE chain.doFilter()<br/>• Wrap request in ContentCachingRequestWrapper<br/>• Wrap response in ContentCachingResponseWrapper<br/>• Record start time"]
        B --> C

        subgraph SERVLET["⚪ DispatcherServlet"]
            C["Finds matching controller"]
            C --> D

            subgraph INTERCEPTOR["🟢 HandlerInterceptor"]
                D["2️⃣ preHandle()<br/>• Request body: ❌ EMPTY<br/>• Response body: ❌ EMPTY"]
                D -->|return true| E

                subgraph CONTROLLER["🟡 Controller"]
                    E["3️⃣ Controller method runs<br/>• Reads request body → NOW CACHED<br/>• Returns response → NOW CACHED"]
                end

                E --> F1["4️⃣ postHandle()<br/>• Request body: ✅ Available<br/>• Response body: ✅ Available"]
                F1 --> G["5️⃣ afterCompletion()<br/>• Request body: ✅ Available<br/>• Response body: ✅ Available"]
            end
        end

        G --> H["6️⃣ AFTER chain.doFilter()<br/>• Read request body from cache<br/>• Read response body from cache<br/>• Save audit to database<br/>• copyBodyToResponse() → send to client"]
    end

    H --> I["🌐 Client receives response"]

    style FILTER fill:#1e3a5f,stroke:#4a9eff,color:#fff
    style SERVLET fill:#2d2d2d,stroke:#888,color:#fff
    style INTERCEPTOR fill:#1a4a1a,stroke:#4aff4a,color:#fff
    style CONTROLLER fill:#4a3a00,stroke:#ffcc00,color:#fff
```

---

## 3. Data Availability Timeline

```mermaid
gantt
    title When is Request/Response Body Available?
    dateFormat X
    axisFormat %s

    section Request Body
    Empty (not read yet)           :crit, 0, 3
    Available (controller read it) :active, 3, 7

    section Response Body
    Empty (not written yet)        :crit, 0, 3
    Cached in wrapper (NOT sent)   :active, 3, 6
    Sent to client                 :done, 6, 7

    section Steps
    1 Filter BEFORE                :milestone, 0, 0
    2 preHandle                    :milestone, 1, 1
    3 Controller                   :milestone, 3, 3
    4 postHandle                   :milestone, 4, 4
    5 afterCompletion              :milestone, 5, 5
    6 Filter AFTER + copyBody      :milestone, 6, 6
```

---

## 4. ContentCachingResponseWrapper — How It Traps Response

```mermaid
flowchart LR
    subgraph WITHOUT_WRAPPER["❌ Without Wrapper"]
        A1["Controller writes response"] --> B1["Real OutputStream"] --> C1["Bytes sent to client immediately"]
    end

    subgraph WITH_WRAPPER["✅ With ContentCachingResponseWrapper"]
        A2["Controller writes response"] --> B2["Fake OutputStream<br/>(in-memory byte array)"] --> C2["Bytes TRAPPED in memory<br/>Available via getContentAsByteArray()"]
        C2 -->|"copyBodyToResponse()"| D2["Real OutputStream → Client"]
    end

    style WITHOUT_WRAPPER fill:#3a1a1a,stroke:#ff6666,color:#fff
    style WITH_WRAPPER fill:#1a3a1a,stroke:#66ff66,color:#fff
```

---

## 5. Filter vs Interceptor — Decision Flowchart

```mermaid
flowchart TD
    A["What do you need to do?"] --> B{"Need to read<br/>request/response BODY?"}
    B -->|Yes| C["✅ Use Filter<br/>OncePerRequestFilter +<br/>ContentCaching wrappers"]
    B -->|No| D{"Need access to<br/>Controller/Handler info?"}
    D -->|Yes| E["✅ Use HandlerInterceptor<br/>Has handler parameter in preHandle"]
    D -->|No| F{"Should it run for<br/>ALL requests including<br/>static resources?"}
    F -->|Yes| G["✅ Use Filter"]
    F -->|No| H["✅ Use HandlerInterceptor"]

    I["Common Use Cases"] --> J["🔵 Filter:<br/>• JWT Authentication<br/>• CORS<br/>• Request/Response Logging<br/>• Compression<br/>• Rate Limiting"]
    I --> K["🟢 Interceptor:<br/>• Authorization checks<br/>• Audit logging (metadata only)<br/>• Performance monitoring<br/>• Tenant resolution"]

    style C fill:#1a3a1a,stroke:#66ff66,color:#fff
    style E fill:#1a3a1a,stroke:#66ff66,color:#fff
    style G fill:#1a3a1a,stroke:#66ff66,color:#fff
    style H fill:#1a3a1a,stroke:#66ff66,color:#fff
```

---

## 6. Exception Scenario

```mermaid
sequenceDiagram
    participant C as Client
    participant F as Filter
    participant I as Interceptor
    participant CT as Controller

    C->>F: Request
    F->>I: 1️⃣ preHandle() ✅
    I->>CT: 2️⃣ Controller
    Note over CT: 💥 Throws RuntimeException!

    CT--xI: Exception propagates
    Note over I: ❌ postHandle() SKIPPED!
    I->>I: 3️⃣ afterCompletion() ✅ STILL RUNS<br/>(exception passed as parameter)

    I-->>F: Exception propagates to filter

    Note over F: 4️⃣ try-finally block<br/>✅ Filter AFTER still runs<br/>✅ Can still read cached data<br/>✅ Audit is captured even on failure

    F-->>C: Error Response (500)
```

> [!IMPORTANT]
> When the controller throws an exception:
> - `postHandle()` is **SKIPPED** ❌
> - `afterCompletion()` **STILL RUNS** ✅ (receives the exception as a parameter)
> - Filter's code after `chain.doFilter()` **STILL RUNS** ✅ (if inside `try-finally`)

---

## Quick Reference Table

| Step | Component | Request Body | Response Body | Sent to Client |
|------|-----------|:---:|:---:|:---:|
| 1 | Filter BEFORE | ❌ | ❌ | ❌ |
| 2 | preHandle | ❌ | ❌ | ❌ |
| 3 | Controller | ✅ (after read) | ✅ (after write) | ❌ |
| 4 | postHandle | ✅ | ✅ | ❌ |
| 5 | afterCompletion | ✅ | ✅ | ❌ |
| 6 | Filter AFTER | ✅ | ✅ | ❌ |
| 7 | copyBodyToResponse() | ✅ | ✅ | ✅ |
