package com.inami.todosimple.controllers;

import com.inami.todosimple.dto.UserRequest;
import com.inami.todosimple.repositories.TaskRepository;
import com.inami.todosimple.services.TaskServise;
import com.inami.todosimple.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping(value = "todosimple/users")
public class UserController {

    private final UserService service;
    private final TaskServise taskServise;

    public UserController(UserService service, TaskServise taskServise){

        this.service = service;
        this.taskServise = taskServise;
    }

    @GetMapping("/{id}")
    public ResponseEntity getUser(@PathVariable(name = "id") Long id){
        var data = service.findUserById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(data);
    }
    @GetMapping("{id}/tasks")
    public ResponseEntity getTaskByUser(@PathVariable(value = "id") Long id ){
        var data = this.taskServise.findTaskByUser(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(data);
    }

    @PostMapping("")
    public ResponseEntity create(@Validated @RequestBody UserRequest request){
        this.service.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Ususario criado com sucesso!");
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@Valid @PathVariable("id") Long id, @RequestBody UserRequest request){
        var data = this.service.updateUser(id,request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Usuario atualizado com sucesso!");
    }
    @PatchMapping("/{id}")
    public ResponseEntity updateFiel(@PathVariable("id") Long id, @RequestBody UserRequest request){
        var data = this.service.updateUser(id,request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Usuario atualizado com sucesso!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable("id") Long id){
        this.service.delete(id);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body("Usuario deletado permanentemente do banco.");
    }

}
