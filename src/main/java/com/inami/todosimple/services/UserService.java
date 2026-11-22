package com.inami.todosimple.services;

import com.inami.todosimple.dto.UserRequest;
import com.inami.todosimple.models.Task;
import com.inami.todosimple.models.User;
import com.inami.todosimple.repositories.UserRepository;
import com.inami.todosimple.shared.esception.DuplicateDataException;
import com.inami.todosimple.shared.esception.NotFoundDataException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.repository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public UserResponse findUserById(Long id){

        User existsUser = this.repository.findById(id)
                .orElseThrow(
                () -> new NotFoundDataException("Ususario  não encontrado!")
        );
        return new UserResponse(
                existsUser.getUsername(),
                existsUser.getTask()
        );
    }

    @Transactional
    public UserResponse create(UserRequest request){

        Optional<User> existsUser = this.repository.findByUsername(request.username());

        if(existsUser.isPresent()){
            throw new DuplicateDataException("Ususaro já existe no banco de dados.");
        }
        var data  = this.repository.save(this.toEntity(request));
        return new UserResponse(data.getUsername(),data.getTask());
    }
@Transactional
    public UserResponse updateUser(Long id,UserRequest request){

        if(request.id() == null){
            throw new IllegalArgumentException("Id não pode ser nulo");
        }
        if(request.id() <= 0){
            throw  new IllegalArgumentException("Informe um identificador válido.");
        }

        if(!request.id().equals(id)){
            throw new IllegalArgumentException(
                    "Informe o identificador referente ao usuario que deseja editar.");
        }

        Optional<User> existsUser = this.repository.findById(id);
        if(existsUser.isEmpty()){
            throw  new NotFoundDataException("Usuario não encontrado");
        }

       User user = this.repository.save(
                helper(existsUser.get(),
                toEntity(request))
        );
        return new  UserResponse(
                user.getUsername(),
                user.tasks);
    }


    public void delete(Long id){
        if(Boolean.TRUE.equals(id == null) || id <= 0){
            throw  new IllegalArgumentException("Identificador não pode ser nulo ou invalido");
        }
        User existsUser =this.repository.findById(id)
                .orElseThrow(() -> new NotFoundDataException("Usuario não foi encontrado"));
        this.repository.delete(existsUser);
    }

    private User helper(User older, User newUser){
        older.setUsername(newUser.getUsername());
        older.setPassword(newUser.getPassword());
        older.setTasks(newUser.getTask());
        return older;
    }

    public User toEntity(UserRequest request){
        String passwordEncoded = passwordEncoder.encode(request.password());
        return new User(
                request.id(),
                request.username(),
                passwordEncoded
        );
    }


    private record UserResponse(String username, List<Task> tasks){
    }

}
