# Context

System Context diagram, level 1 of the [C4 model](README.md): who uses Order Up and which external systems it needs.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}}}%%
flowchart LR
    customer(["<b>Customer</b><br>[Person]<br>Orders meals and collects them"]):::person
    manager(["<b>Restaurant manager</b><br>[Person]<br>Runs menu, stock and opening hours"]):::person
    kitchen(["<b>Kitchen staff</b><br>[Person]<br>Prepares the orders"]):::person
    collection(["<b>Collection staff</b><br>[Person]<br>Hands over the orders"]):::person

    system["<b>Order Up</b><br>[Software system]<br>Takeaway orders, from the menu to the collection"]:::system

    llm["<b>LLM provider</b><br>[External system]<br>Runs the language model"]:::external
    mail["<b>Email server</b><br>[External system]<br>Delivers password reset links to customers and staff"]:::external
    payprov["<b>Payment provider</b><br>[External system]<br>Simulates online payments"]:::external

    customer -->|"gets meal suggestions, orders, pays and follows orders"| system
    manager -->|"manages menu, stock, opening hours and staff roles, reads summaries"| system
    kitchen -->|"accepts and prepares orders, records waste"| system
    collection -->|"confirms the handover, records payments"| system

    system -->|"asks for meal suggestions"| llm
    system -->|"sends emails"| mail
    system -->|"requests payments and refunds, gets the results"| payprov

    classDef person fill:#08427B,stroke:#052E56,color:#FFFFFF
    classDef system fill:#1168BD,stroke:#0B4884,color:#FFFFFF
    classDef external fill:#6B6B6B,stroke:#4A4A4A,color:#FFFFFF
```


Next level: [Containers](containers.md).
