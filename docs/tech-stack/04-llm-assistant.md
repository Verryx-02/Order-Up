# LLM assistant

| **#** | **Category** | **Required by** | **Tool** |
| --- | --- | --- | --- |
| **24** | LLM integration library | A | Spring AI |
| **25** | LLM provider | A | External provider |
| **26** | LLM actuators | A | Spring AI tools |
| **27** | LLM evaluation | S | JUnit golden set, with Spring AI evaluators as a secondary check |

## 24. LLM integration library

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring AI** | **Spring-native; tool calling, so the model asks our code for dishes and stock; several providers behind one interface; built-in evaluators** | **Fast-moving project; its version must match Spring Boot's** |
| LangChain4j | Mature Java library with many providers and a Spring Boot starter | Looser integration with Spring |

**Decision: Spring AI.** Reasons:

- **Same ecosystem as the backend.** The [backend framework](02-backend.md#11-backend-framework) is Spring Boot, and Spring AI follows its conventions (auto-configuration, beans, properties), so the assistant code looks like the rest of the code base.
- **Tool calling and structured output.** The model asks our code for dishes and stock ([row 26](#26-llm-actuators)) and returns a structured proposal, which the backend validates before the customer confirms it.
- **Providers behind one interface.** Switching provider, or moving to a self-hosted model ([row 25](#25-llm-provider)), is a configuration change.
- **Built-in evaluators** for the secondary check on explanations ([row 27](#27-llm-evaluation)).

LangChain4j could do the same job, but it brings its own conventions on top of Spring. Spring AI moves fast, so we pin the version that matches our Spring Boot version.

## 25. LLM provider

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| External provider (OpenAI, Anthropic, and others) | Best answers and most reliable tool calling; No hardware needed | Costs per request; API key to protect; data leaves your machine |
| Local model | No cost per request; works offline; Data stays local | Needs a strong machine (GPU, RAM); Slower |

We use an external provider, because that is what the system we build will actually call.

**Data protection.** Customers' dietary requests can contain health data (allergies, coeliac disease) or reveal religion (halal, kosher). Both are special categories under the GDPR. Calling the provider from the backend hides the customer's identity from the provider, but the data stays personal: Order Up can still link each conversation to a customer, and the free text itself can name people. In a real deployment we would:

1. First assess hosting the model ourselves, which keeps the data entirely in our system. The assessment means testing the model on the target hardware: answer quality, tool calling and response times under the expected number of concurrent users.
2. Otherwise choose a provider that processes data in the EU, does not train on API data and signs a data processing agreement, and comply with the rest of the GDPR (explicit consent, notice to the user in the assistant, sending as little personal data as possible).

## 26. LLM actuators

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Spring AI tools** | **Run inside the backend and call the other modules' public APIs; tools, prompt and validator ship and are evaluated together; plain Spring beans, easy to unit test; can later be exposed through Spring AI's MCP server starter** | **Changing a tool means redeploying the backend; only our own assistant can use the tools** |
| Spring MCP server | New or changed tools without redeploying the chat agent; tools reusable by other agents and clients | Microservice architecture: second deployable, pipeline and service-to-service authentication; Easy to break components boundaries (from the hexagonal architecture), e.g. by reading the database directly and duplicating the availability rule; tool changes reach the assistant without running the evaluation |

**Decision: Spring AI tools.** See [ADR 0005](../decisions/adr/0005-assistant-tools-in-backend.md). Reasons:

- **Keeps the modular monolith.** The tools live in the assistant module and call only the other modules' public APIs, which the [module boundary checks](02-backend.md#13-module-boundary-checks) verify. A separate MCP server would be a second deployable: in effect the microservice extraction that the [architectural style](02-backend.md#9a-system-architecture) leaves for later.
- **One implementation of availability.** What can still be ordered is computed only by the `availability` module ([ADR 0008](../decisions/adr/0008-availability-module.md)); nothing duplicates the rule or reads the tables of other modules.
- **Tool changes go through the evaluation.** Tool names and descriptions steer the model, so they ship with the prompt and the validator, and every change runs the golden set ([row 27](#27-llm-evaluation)).
- **Easy to test.** Tools are plain Spring beans, tested with a mocked chat model on every pull request.
- **Read-only tools.** No tool changes data. Adding to the cart is a normal cart API call made by the client after the customer confirms the proposal, which is how the assistant meets the confirmation requirement ([ADR 0006](../decisions/adr/0006-assistant-proposes-backend-validates.md)).

We revisit this if a second consumer (another agent or an external client) needs the tools: Spring AI can expose the same tool beans as an MCP server.

## 27. LLM evaluation

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| JUnit "golden set": a fixed list of customer questions, each answer checked by rules (dishes exist, total under budget, no unavailable items, no allergen claims) | Repeatable; fits the existing tests; checks are rules, not opinions | Calls the real model, so it costs money and varies slightly; run it as a separate job, not on every pull request |
| Spring AI evaluators | Can judge relevance of free text | An LLM judging an LLM is less deterministic |
| Manual evaluation | Finest judgement | Slow |
| Unit tests with a mocked chat model | Fast and free; run on every pull request; test the tools and the validator in isolation | Do not test the model's answers |

The JUnit golden set is the main evaluation, because the shared requirements ask to assess the suggestions against the proposal's constraints, and its rules check exactly those. It runs against the real model as a separate pipeline job. The evaluation has three layers:

1. **Unit tests with a mocked chat model**, on every pull request: the tools return the right data and the validator drops dishes that do not exist, unavailable items, wrong totals and allergen claims without data.
2. **Golden set**, as a separate job: representative customer requests through the whole assistant workflow, each answer checked by the rules.
3. **Spring AI evaluators**, as a secondary check on the free-text explanations, which rules cannot judge.