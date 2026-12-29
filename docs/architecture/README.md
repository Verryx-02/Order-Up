# Architecture

The structure of Order Up with the [C4 model](https://c4model.com): four levels, each one a zoom into the previous.

| Level | C4 diagram | Question it answers |
| --- | --- | --- |
| 1 | [Context](context.md) | Who uses Order Up, and which external systems does it need? |
| 2 | [Containers](containers.md) | Which parts run on their own, and how do they communicate? |
| 3 | [Components](components.md) | Which modules is the backend made of, and who depends on whom? |
| 4 | [Code](code.md) | Which interfaces does each module offer, and which types do they use? |

The reasons behind these choices are in the [decision records](../decisions/README.md).
To describe a single module, copy the [module template](module-template.md).
