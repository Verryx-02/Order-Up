<div align="center">

# 🍽️ Order Up

**Restaurant ordering and kitchen management, from menu to collection**

Group project for *Advanced Software Engineering*

![Status](https://img.shields.io/badge/status-in%20development-yellow)
![Milestone 1](https://img.shields.io/badge/milestone%201-17.12.2026-blue)

[Overview](#-overview) •
[Features](#-features) •
[Roles](#-roles) •
[Order lifecycle](#-order-lifecycle) •
[Menu assistant](#-conversational-menu-assistant) •
[Tech stack](#-tech-stack) •
[Roadmap](#-roadmap) •
[Team](#-team)

</div>

---

## 📖 Overview

Order Up coordinates takeaway orders from menu selection through preparation to collection. Customers browse the menu, customize meals, pick a collection slot and follow their order's progress, while restaurant staff manage availability and organize kitchen work.

The system is made of two applications:

| Application | Customers | Staff |
|---|---|---|
| **Web app** | Browse, order, pay, track | Menu, recipes, stock and capacity administration, kitchen board, collection handling, service summaries |
| **Small-device app** (e.g. Android) | Browse, cart and checkout, tracking, collection references | Assigned orders, preparation status, ingredient availability, waste recording |

Both applications include a **conversational menu assistant** powered by an LLM.

**Scope:** a single restaurant with multiple staff members, handling a realistic lunch or evening rush with limited portions, limited collection capacity and changing availability.

## ✨ Features

### Accounts and access
- Registration, login, logout and account management
- Role-based permissions; customers can access only their own orders and payment information
- Password change, and recovery through a time-limited, single-use email link, from both applications (a local test mailbox is used for demos)

### Menu, inventory and availability
- Categorized dishes with descriptions, prices, photos, ingredients and allergen information
- Customization options (portion size, extras) with explicit price differences and valid combinations
- Submitted orders keep their selected options and agreed prices, even if the menu changes later
- Ingredient stock tracked as **on hand**, **reserved** and **available**, with recipes per dish, portion size and customization
- Deliveries, corrections and waste recorded with a reason, plus low-stock warnings and a stock-movement history
- Service hours, per-dish limits for a service period and manual "unavailable" switches

### Ordering and payment
- Editable cart with an itemized total and capacity-limited collection slots
- Prices, stock, portion limits and slot availability rechecked at checkout, with confirmation of any change
- Ingredients and capacity reserved together at submission, so simultaneous purchases cannot oversell
- Payment on collection, or simulated online payment through a sandbox (no real money involved)
- Unpaid online orders expire after a visible deadline, releasing stock and capacity; late payments are refunded or resolved by staff, without reopening the order
- Simulated refunds for eligible cancellations; failed and repeated payment confirmations are handled

### Kitchen and collection
- Kitchen board of accepted orders by planned collection time, where staff take charge of an order and mark it preparing or ready
- Consistent updates when several staff members use the board at once
- Order reference, status timeline and in-app notifications (accepted, delayed, ready, cancelled)
- Single handover confirmation per order, with payment recording for pay-on-collection orders
- Revised collection estimates, and closing of uncollected orders with a reason (payment record kept, food never returned to stock)
- Order details protected: knowing a reference is not enough to access someone else's order
- Order history, receipts and a manager overview of sales, cancellations and preparation times, distinguishing paid, refunded and unpaid amounts

## 👥 Roles

| Role | Responsibilities |
|---|---|
| **Customer** | Orders meals, chooses collection slots, pays and tracks their own orders |
| **Restaurant manager** | Maintains menu, recipes and stock; assigns staff roles; reviews the service overview |
| **Kitchen staff** | Manages preparation; records ingredient usage and waste |
| **Collection staff** | Confirms handover and records payment on collection |

Staff roles are assigned by managers and can never be self-assigned.

## 🔄 Order lifecycle

```
Submitted ──▶ Accepted ──▶ Preparing ──▶ Ready ──▶ Collected

Exit states: Rejected · Cancelled
```

Every transition is timestamped. The key rules:

- Customers can cancel only **before preparation starts**
- Staff must give a **reason** for rejecting or cancelling an order
- Online-payment orders enter preparation only **after payment is confirmed**; pay-on-collection orders follow a separate approval path
- Reserved ingredients are **consumed when preparation starts** and released if the order fails or is cancelled before that
- Cancelling after preparation never restores consumed ingredients
- Repeated submissions and repeated payment confirmations never create duplicates
- Payment status is tracked separately from preparation status

## 🤖 Conversational menu assistant

Customers describe what they want in everyday language:

> *"Something warm, not too spicy, with no meat, and under 15 euros."*

The assistant interprets the request, handles follow-up questions and explains its suggestions. Its guarantees:

- ✅ Suggestions are grounded in the actual menu, allowed customizations and current ingredient availability
- ✅ Proposed meals respect recipe quantities, prices, available stock and dietary constraints
- ✅ Unavailable dishes or extras are replaced only with available alternatives or permitted substitutions, with the difference explained
- ✅ Adding items to the cart requires the customer's confirmation
- ❌ It never invents dishes, substitutions or stock levels
- ❌ It never infers allergen safety from a dish name or from missing information; unresolved dietary questions are shown explicitly

Suggestions do not reserve ingredients: stock is checked again at checkout.

## 🧩 Optional extensions

Candidate features, to be selected by the team:

- [ ] Table reservations
- [ ] Repeat orders and favorites
- [ ] Group orders
- [ ] Scheduled preorders
- [ ] Kitchen stations
- [ ] Loyalty program
- [ ] Pickup codes
- [ ] Customer feedback

## 🛠️ Tech stack

| Area | Technology |
|---|---|
| Backend | _TBD_ |
| Web app | _TBD_ |
| Small-device app | _TBD_ |
| Database | _TBD_ |
| LLM integration | _TBD_ |
| Build and CI/CD | _TBD_ |
| Testing and code quality | _TBD_ |


## 🗺️ Roadmap

| Milestone | Date | Goals |
|---|---|---|
| **Milestone 1** | 17.12.2026 | Technical setup and proof of concept; first functionality implemented, tested and usable in production; CI pipeline running; short presentation |
| **Milestone 2** | 21.01.2027 / 28.01.2027 | Feature complete; acceptance and performance tests in the pipeline; merged and reviewed pull requests deploy directly to production; operation and observation running; final presentation |

## 🧪 Engineering practices

- Scrum with (bi-)weekly meetings
- Changes reach the main branch through reviewed pull requests
- Automated testing and continuous integration
- Design decisions documented and justified

## 👨‍💻 Team

| Name | GitHub |
|---|---|
| _TBD_ | [Verryx-02](https://github.com/Verryx-02) |
| _TBD_ | _TBD_ |
| _TBD_ | _TBD_ |
| _TBD_ | _TBD_ |
| _TBD_ | _TBD_ |

## 🤝 Use of AI