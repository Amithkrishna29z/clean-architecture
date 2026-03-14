# 🏗️ Clean Architecture — Todo Application (Java)

## 📖 What is Clean Architecture?

**Clean Architecture** is a software design philosophy introduced by **Robert C. Martin (Uncle Bob)**. It organizes code into distinct layers so that the **business logic** stays independent of frameworks, databases, and UI — making the system easier to **test, maintain, and scale**.

### Core Principles

| Principle | Description |
|---|---|
| **Independence of Frameworks** | Business logic doesn't depend on any specific library or framework. |
| **Testability** | Use cases and entities can be tested without UI, database, or external services. |
| **Independence of UI** | The UI can change without affecting the business rules. |
| **Independence of Database** | You can swap from MySQL to MongoDB (or in-memory) without touching business logic. |
| **Dependency Rule** | Source code dependencies always point **inward** — outer layers depend on inner layers, never the reverse. |

### The Layers (Inside → Outside)

```
┌──────────────────────────────────────────────────┐
│                    Adapters                       │  ← Controllers, Repositories (implementations)
│  ┌──────────────────────────────────────────────┐│
│  │               Use Cases                      ││  ← Application-specific business rules
│  │  ┌──────────────────────────────────────────┐││
│  │  │              Entities                    │││  ← Core business objects (innermost)
│  │  └──────────────────────────────────────────┘││
│  └──────────────────────────────────────────────┘│
└──────────────────────────────────────────────────┘
```

---

## 📂 Project Structure

```
clean architecture/
├── Main.java                             # Entry point — wires all layers together
├── entity/
│   └── Todo.java                         # Core business entity
├── usecase/
│   ├── TodoRepository.java               # Repository interface (port)
│   ├── AddTodoUseCase.java               # Use case: Add a new todo
│   └── GetTodosUseCase.java              # Use case: Retrieve all todos
└── adapter/
    ├── InMemoryTodoRepository.java        # Repository implementation (adapter)
    └── TodoController.java                # Controller — user-facing interface
```

---

## 🔍 Code Explanation — Layer by Layer

---

### 1️⃣ Entity Layer — `entity/Todo.java`

> **Purpose:** Defines the core business object. This is the **innermost layer** and has **zero dependencies** on any other layer.

```java
package entity;

public class Todo {

    private String title;
    private Boolean completed;

    // Creates a new Todo with the given title, defaulting to not completed
    public Todo(String title) {
        this.title = title;
        this.completed = false;
    }

    // Marks the todo as completed
    public void complete() {
        this.completed = true;
    }

    public String getTitle() {
        return title;
    }

    public Boolean isCompleted() {
        return completed;
    }
}
```

**Key Points:**
- `Todo` is a **plain Java object (POJO)** — no framework annotations, no database logic.
- It contains business behavior (`complete()`) alongside its data.
- Since it sits at the core, **no other layer's changes can break this class**.

---

### 2️⃣ Use Case Layer — Business Rules

This layer contains the **application-specific business rules**. It defines *what* the system does, but not *how* data is stored.

#### `usecase/TodoRepository.java` — The Port (Interface)

> **Purpose:** Declares the contract for data persistence. The use case layer defines *what* it needs; the adapter layer provides *how*.

```java
package usecase;

import java.util.List;
import entity.Todo;

public interface TodoRepository {
    void save(Todo todo);
    List<Todo> findAll();
}
```

**Key Points:**
- This is an **interface**, not an implementation — this is the heart of the **Dependency Inversion Principle (DIP)**.
- The use case layer depends on this abstraction. The concrete implementation (`InMemoryTodoRepository`) lives in the outer adapter layer.
- If you want to switch to a database (e.g., MySQL, PostgreSQL), you only need to write a new class implementing this interface — **no use case code changes**.

---

#### `usecase/AddTodoUseCase.java` — Add a Todo

> **Purpose:** Encapsulates the business logic for adding a new todo item.

```java
package usecase;

import entity.Todo;

public class AddTodoUseCase {

    private TodoRepository repository;

    // Dependency injection via constructor
    public AddTodoUseCase(TodoRepository repository) {
        this.repository = repository;
    }

    // Creates a Todo entity and saves it through the repository
    public void execute(String title) {
        Todo todo = new Todo(title);
        repository.save(todo);
    }
}
```

**Key Points:**
- Receives a `TodoRepository` via **constructor injection** — it doesn't know if the storage is in-memory, a database, or a file.
- The `execute()` method is the single responsibility of this use case: **create a Todo and persist it**.
- This class is highly **testable** — you can pass a mock repository in unit tests.

---

#### `usecase/GetTodosUseCase.java` — Retrieve All Todos

> **Purpose:** Encapsulates the business logic for retrieving all stored todo items.

```java
package usecase;

import java.util.List;
import entity.Todo;

public class GetTodosUseCase {

    private TodoRepository repository;

    // Dependency injection via constructor
    public GetTodosUseCase(TodoRepository repository) {
        this.repository = repository;
    }

    // Returns the complete list of todos from the repository
    public List<Todo> execute() {
        return repository.findAll();
    }
}
```

**Key Points:**
- Mirrors the same injection pattern as `AddTodoUseCase`.
- Keeps retrieval logic separated from add logic — following the **Single Responsibility Principle (SRP)**.

---

### 3️⃣ Adapter Layer — Interface Adapters

This is the **outermost layer** in this project. It contains the concrete implementations that adapt external concerns (storage, UI) to the use case layer.

#### `adapter/InMemoryTodoRepository.java` — Repository Implementation

> **Purpose:** Provides an in-memory implementation of the `TodoRepository` interface using an `ArrayList`.

```java
package adapter;

import java.util.ArrayList;
import java.util.List;

import entity.Todo;
import usecase.TodoRepository;

public class InMemoryTodoRepository implements TodoRepository {

    private List<Todo> todos = new ArrayList<>();

    @Override
    public void save(Todo todo) {
        todos.add(todo);
    }

    @Override
    public List<Todo> findAll() {
        return todos;
    }
}
```

**Key Points:**
- **Implements** the `TodoRepository` interface defined in the use case layer — this is the **Dependency Inversion** in action.
- Uses a simple `ArrayList` for storage. In a real application, this could be replaced with JDBC, JPA/Hibernate, or any database adapter.
- Notice the dependency direction: this adapter class depends on `usecase.TodoRepository` (inward), **not** the other way around.

---

#### `adapter/TodoController.java` — Controller

> **Purpose:** Acts as the entry point for user interactions. It delegates work to the appropriate use cases.

```java
package adapter;

import java.util.List;

import entity.Todo;
import usecase.AddTodoUseCase;
import usecase.GetTodosUseCase;

public class TodoController {

    private AddTodoUseCase addTodoUseCase;
    private GetTodosUseCase getTodosUseCase;

    // Receives both use cases via constructor injection
    public TodoController(AddTodoUseCase addTodoUseCase, GetTodosUseCase getTodosUseCase) {
        this.addTodoUseCase = addTodoUseCase;
        this.getTodosUseCase = getTodosUseCase;
    }

    // Delegates adding a todo to the AddTodoUseCase
    public void addTodo(String title) {
        addTodoUseCase.execute(title);
    }

    // Retrieves and prints all todos
    public void printTodos() {
        List<Todo> todos = getTodosUseCase.execute();
        for (Todo todo : todos) {
            System.out.println(todo.getTitle() + " - Completed: " + todo.isCompleted());
        }
    }
}
```

**Key Points:**
- The controller **does not contain business logic** — it only coordinates between the user and the use cases.
- In a web application, this would be a REST controller (e.g., Spring `@RestController`). Here it's a simple Java class for demonstration.
- It depends on **use case classes**, not on the entity or repository directly.

---

### 4️⃣ Main.java — Composition Root

> **Purpose:** Wires all the layers together using **manual dependency injection**. This is the only place that knows about all layers.

```java
import adapter.InMemoryTodoRepository;
import adapter.TodoController;
import usecase.AddTodoUseCase;
import usecase.GetTodosUseCase;

public class Main {

    public static void main(String[] args) {

        // 1. Create the adapter (repository implementation)
        InMemoryTodoRepository repository = new InMemoryTodoRepository();

        // 2. Create the use cases, injecting the repository
        AddTodoUseCase addUseCase = new AddTodoUseCase(repository);
        GetTodosUseCase getUseCase = new GetTodosUseCase(repository);

        // 3. Create the controller, injecting the use cases
        TodoController controller = new TodoController(addUseCase, getUseCase);

        // 4. Use the controller to perform operations
        controller.addTodo("Learn clean Architecture");
        controller.addTodo("build accounting software");

        System.out.println("Todos added successfully");
        controller.printTodos();
    }
}
```

**Key Points:**
- This is the **Composition Root** — the single place where all dependencies are assembled.
- Notice the build-up order: `Repository → Use Cases → Controller`. Each layer only receives what it needs.
- In a real project, a **DI framework** (like Spring or Guice) would handle this wiring automatically.

---

## 🔄 Dependency Flow Diagram

```
Main.java (Composition Root)
    │
    ├── creates ──→ InMemoryTodoRepository  (implements TodoRepository)
    │                       │
    ├── creates ──→ AddTodoUseCase ─────────→ depends on TodoRepository (interface)
    │                                                     │
    ├── creates ──→ GetTodosUseCase ────────→ depends on TodoRepository (interface)
    │                                                     │
    └── creates ──→ TodoController ─────────→ depends on AddTodoUseCase & GetTodosUseCase
```

> **All dependencies point inward** — adapters depend on use cases, use cases depend on entities. Entities depend on nothing.

---

## ▶️ How to Run

### Prerequisites
- **Java JDK 8+** installed
- Terminal / Command Prompt

### Compile & Run

```bash
# Navigate to the project root
cd "clean architecture"

# Compile all Java files
javac -d out Main.java entity/Todo.java usecase/*.java adapter/*.java

# Run the application
java -cp out Main
```

### Expected Output

```
Todos added successfully
Learn clean Architecture - Completed: false
build accounting software - Completed: false
```

---

## ✅ Benefits Demonstrated in This Project

| Benefit | How It's Shown |
|---|---|
| **Separation of Concerns** | Each layer has a single, well-defined responsibility. |
| **Dependency Inversion** | Use cases depend on `TodoRepository` interface, not `InMemoryTodoRepository`. |
| **Easy to Swap Storage** | Replace `InMemoryTodoRepository` with a database adapter — zero changes to use cases. |
| **Testability** | Use cases can be unit tested with mock repositories. |
| **Single Responsibility** | `AddTodoUseCase` and `GetTodosUseCase` each handle one specific operation. |

---

## 🧠 Key Design Patterns Used

1. **Dependency Injection (DI)** — Dependencies are passed through constructors, not created internally.
2. **Repository Pattern** — `TodoRepository` abstracts data access behind an interface.
3. **Dependency Inversion Principle (DIP)** — High-level modules (use cases) don't depend on low-level modules (adapters). Both depend on abstractions (interfaces).
4. **Single Responsibility Principle (SRP)** — Each class has one reason to change.

---

## 📚 References

- [Clean Architecture by Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)
- [Dependency Inversion Principle](https://en.wikipedia.org/wiki/Dependency_inversion_principle)
