package adapter;

import java.util.List;

import entity.Todo;
import usecase.AddTodoUseCase;
import usecase.GetTodosUseCase;

public class TodoController {

    private AddTodoUseCase addTodoUseCase;
    private GetTodosUseCase getTodosUseCase;

    public TodoController(AddTodoUseCase addTodoUseCase,GetTodosUseCase getTodosUseCase) {
        this.addTodoUseCase=addTodoUseCase;
        this.getTodosUseCase=getTodosUseCase;

    }

    public void addTodo(String title) {
        addTodoUseCase.execute(title);
    }

    public void printTodos() {
        List<Todo> todos= getTodosUseCase.execute();
        for(Todo todo:todos) {
            System.out.println(todo.getTitle()+" - Completed: "+todo.isCompleted());
        }
    }
    
}
