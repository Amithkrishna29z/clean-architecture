package entity;

public class Todo {

    private String title;
    private Boolean completed;

    public Todo(String title) {
        this.title=title;
        this.completed=false;
    }

    public void complete() {
        this.completed=true;
    }

    public String getTitle() {
        return title;
    }

    public Boolean isCompleted() {
        return completed;
    }   
} 
