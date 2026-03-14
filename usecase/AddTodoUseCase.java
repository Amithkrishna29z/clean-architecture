package usecase;

import entity.Todo;

public class AddTodoUseCase {

    private TodoRepository repository;

    public AddTodoUseCase(TodoRepository repository) {
        this.repository=repository;
    }

    public void execute(String title) {
        Todo todo= new Todo(title);
        repository.save(todo);
    }



}