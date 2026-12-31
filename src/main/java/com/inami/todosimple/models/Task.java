    package com.inami.todosimple.models;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@Table(name = Task.TABLE_NAME)
public class Task {

    public static final String TABLE_NAME ="task";

    public interface CreateTask{}
    private interface UpdateTask{}
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @NotNull(groups = CreateTask.class)
    @NotEmpty(groups = CreateTask.class)
    private String title;

    @NotNull(groups = CreateTask.class)
    @NotEmpty(groups = CreateTask.class)
    private String description;

    public Task(){}
    public Task(Long id, User user, String title, String description){
        this.id = id;
        this.user = user;
        this.title = title;
        this.description = description;
    }

    public void setId(Long id){
        this.id = id;
    }
    public Long getId(){
        return this.id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj == null){return false;};
        if( ! (obj instanceof Task)) {
            return false;
        }

        Task otherTask = (Task) obj;
        if(this.id == null){
            if(this.id != null){
                return false;
            }else if( this.id.equals(otherTask.id)){
                return false;
            }
        }

        return Objects.equals(id,otherTask.id)
                && Objects.equals(user, otherTask.user)
                && Objects.equals(title, otherTask.title)
                && Objects.equals(description, otherTask.description);
    }

    @Override
    public int hashCode(){
         final int prime = 31;
         int result = 1;
         result = prime * result + ((this.id == null) ? 0: this.id.hashCode());
        return result;
    }
}
