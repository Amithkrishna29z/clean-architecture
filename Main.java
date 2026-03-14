import adapter.InMemoryTodoRepository;
import adapter.TodoController;
import usecase.AddTodoUseCase;
import usecase.GetTodosUseCase;

public class Main {

    public static void main(String[] args) {
        
        InMemoryTodoRepository repository= new InMemoryTodoRepository();
        AddTodoUseCase addUseCase=new AddTodoUseCase(repository);
        GetTodosUseCase getUseCase=new GetTodosUseCase(repository);
        TodoController controller=new TodoController(addUseCase,getUseCase);

        controller.addTodo("Learn clean Architecture");
        controller.addTodo("build accounting software");

        System.out.println("Todos added successfully");
        controller.printTodos();
    }
    
}
