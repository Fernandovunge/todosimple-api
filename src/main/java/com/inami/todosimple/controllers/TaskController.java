package com.inami.todosimple.controllers;

import com.inami.todosimple.dto.TaskRequest;
import com.inami.todosimple.dto.TaskResponse;
import com.inami.todosimple.models.Task;
import com.inami.todosimple.models.Task.*;
import com.inami.todosimple.services.TaskServise;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.servlet.Servlet;
import javax.validation.Valid;
import java.net.URI;
import java.util.List;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/todosimple/tasks")
public class TaskController {

    private TaskServise service;

    public TaskController(TaskServise service){
        this.service = service;
    }

    @GetMapping("")
    public ResponseEntity getAll(){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.service.findAllTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> findById(@PathVariable("id") Long id){
        var responde = this.service.findById(id);
        System.out.printf("resposta: " + responde);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responde);
    }

    @PostMapping("")
    @Validated(CreateTask.class)
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request){
        System.out.printf(" Dados recebidos da requisição: "+ request);

        this.service.create(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(request.id()).toUri();
        return ResponseEntity.created(uri)
                .build();
    }


}
