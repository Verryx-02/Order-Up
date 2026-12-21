# Containers

Container diagram, level 2 of the [C4 model](README.md): the parts of Order Up that run on their own, and how they communicate.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
flowchart TB
    users(["<b>Customers and staff</b><br>[Person]"]):::person

    subgraph orderup["Order Up [Software system]"]
        web["<b>Web app</b><br>[Container: Spring Boot, Thymeleaf, htmx]<br>Pages for customers and staff"]:::container
        backend["<b>Backend</b><br>[Container: Spring Boot]<br>All business rules, in modules"]:::container
        db[("<b>Database</b><br>[Container: PostgreSQL]<br>Business data and login sessions")]:::container
        photos["<b>Photo storage</b><br>[Container: S3-compatible storage]<br>Dish photos"]:::container
    end

    llm["<b>LLM provider</b><br>[External system]<br>Runs the language model"]:::external
    mail["<b>Email server</b><br>[External system]<br>Delivers password reset links to customers and staff"]:::external
    payprov["<b>Payment provider</b><br>[External system]<br>Simulates online payments"]:::external

    users -->|"order meals and run the restaurant [HTTP]"| web
    web -->|"gets and sends all data [REST, JSON]"| backend
    backend -->|"reads and writes [SQL]"| db
    backend -->|"stores photos [S3 API]"| photos
    backend -->|"asks for suggestions [HTTPS]"| llm
    backend -->|"sends emails [SMTP]"| mail
    backend -->|"requests payments and refunds, gets the results [HTTPS]"| payprov

    classDef person fill:#08427B,stroke:#052E56,color:#FFFFFF
    classDef container fill:#2E73B8,stroke:#1F5082,color:#FFFFFF
    classDef external fill:#6B6B6B,stroke:#4A4A4A,color:#FFFFFF
    style orderup fill:none,stroke:#6B6B6B,stroke-dasharray:5 5
```

- The web app has no business rules and no database access ([TDR 0003](../decisions/tdr/0003-thymeleaf-htmx-web-app.md)).
- The backend and the web app keep nothing in memory between requests, so each can run in several copies.

Next level: [Components](components.md) of the backend.
