package adapter;

import java.util.ArrayList;
import java.util.List;

import entity.Todo;
import usecase.TodoRepository;

public class InMemoryTodoRepository implements TodoRepository {

    private List<Todo> todos= new ArrayList<>();

    @Override
    public void save(Todo todo) {
        todos.add(todo);
    }

    @Override
    public List<Todo> findAll() {
        return todos;
    }
    
}
