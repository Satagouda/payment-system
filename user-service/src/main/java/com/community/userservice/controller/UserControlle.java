package com.payment.userservice.controller;

import com.payment.userservice.entity.AppUser;
import com.payment.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository repository;

    @PostMapping
    public AppUser create(@RequestBody AppUser user) {
        return repository.save(user);
    }

    @GetMapping
    public List<AppUser> getAll() {
        return repository.findAll();
    }
}
