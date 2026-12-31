package com.inami.todosimple.services;

import com.inami.todosimple.dto.TaskRequest;
import com.inami.todosimple.dto.TaskResponse;
import com.inami.todosimple.models.Task;
import com.inami.todosimple.models.User;
import com.inami.todosimple.repositories.TaskRepository;
import com.inami.todosimple.repositories.UserRepository;
import com.inami.todosimple.shared.exception.DuplicateDataException;
import com.inami.todosimple.shared.exception.IllegalIdentifictorException;
import com.inami.todosimple.shared.exception.NotFoundDataException;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class TaskServise {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskServise(TaskRepository repository, UserRepository userRepository){
        this.taskRepository = repository;
        this.userRepository = userRepository;
    }

    public TaskResponse findById(Long id){

        if(id == null || id <= 0){
            throw new IllegalIdentifictorException("O id não pode ser nulo ou inválido.");
        }

        Task exists = this.taskRepository.findById(id)
                .orElseThrow(
                        () -> new NotFoundDataException("Não existe nenhuma tarefa com este identificador.")
                );

        System.out.printf(exists.getDescription());
        return  new TaskResponse(
                exists.getTitle(),
                exists.getDescription(),
                exists.getUser()
        );
    }

    @Transactional
    public TaskResponse create(TaskRequest request){
        System.out.printf("Requisiçã que acabou de chegar: " + request);
        this.userRepository.findById(request.user().getId())
                .orElseThrow(
                        () -> new NotFoundDataException("Não foi encotrado nenhum usuario com este identificdor," +
                                "informe um valor válido para poder criar a tarefa.")
                );
        Optional existsTaskId = this.taskRepository.findById(request.id());

        if(existsTaskId.isPresent()){
            throw new DuplicateDataException("Já existe uma tarefa com  no banco de dados com essas informações.");
        }

        var savedtask = this.taskRepository.save(this.toEntity(request));
        return new TaskResponse(
                savedtask.getTitle(),
                savedtask.getDescription(),
                savedtask.getUser()
        );
    }

    @Transactional
    public TaskResponse update(Long id,TaskRequest request){

        if(!(id == request.id())){
            throw  new IllegalIdentifictorException("");
        }

        User existUser = this.userRepository.findById(request.user().getId())
                .orElseThrow(
                        () -> new NotFoundDataException("Não foi encotrado nenhum usuario com este identificdor," +
                                "informe um valor válido para poder criar a tarefa.")
                );

        if(!(existUser.getId() == request.user().getId())){
            throw new IllegalIdentifictorException("Os identificadores do usuario proprietário não correspondem.");
        }

        Task existsTaskId = this.taskRepository.findById(request.id())
                .orElseThrow(
                        () -> new NotFoundDataException("Não foi encotrado nenhuma tarefa com este identificdor")
                );;

        var taskUpdated = modifier(existsTaskId, this.toEntity(request));
        var savedtask = this.taskRepository.save(taskUpdated);

        return new TaskResponse(
                savedtask.getTitle(),
                savedtask.getDescription(),
                savedtask.getUser()
        );
    }

    private Task modifier(Task oldTask, Task newTask){
        oldTask.setId(newTask.getId());
        oldTask.setTitle(newTask.getTitle());
        oldTask.setDescription(newTask.getDescription());
        oldTask.setUser(newTask.getUser());
        return newTask;
    }
    public List<Task> findAllTasks(){
        return this.taskRepository.findAll();
    }

    public List findTaskByUser(Long id){
        if(id == null || id <= 0){
            throw  new IllegalIdentifictorException("Informe um identificador válido!");
        }

        User user = this.userRepository.findById(id).orElseThrow(
                () -> new NotFoundDataException("Não existe nenhum usuario com esse identificador")
        );
        List tasks = this.taskRepository.findByUser_Id(user.getId());
        if(tasks.isEmpty()){
            throw new NotFoundDataException("Ainda não criou nenhuma tarefa " + user.getUsername());
        }
        return tasks;
    }


    private Task toEntity(TaskRequest request){
        return new Task(
                request.id(),
                request.user(),
                request.title(),
                request.description()
        );
    }
}
