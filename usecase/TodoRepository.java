package usecase;

import java.util.List;
import entity.Todo;

public interface TodoRepository {
    void save(Todo todo);
    List<Todo> findAll();
} 
