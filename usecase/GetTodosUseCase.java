package usecase;

import java.util.List;

import entity.Todo;

public class GetTodosUseCase {

    private TodoRepository repository;

    public GetTodosUseCase(TodoRepository repository) {
        this.repository=repository;
    }

    public List<Todo> execute() {
        return repository.findAll();
    }
    
}
