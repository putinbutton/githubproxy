package com.example.githubproxy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GithubRepositoryController {

    private final GithubRepositoryService service;

    GithubRepositoryController(GithubRepositoryService service) {
        this.service = service;
    }

    @GetMapping("/users/{username}/repositories")
    List<Repository> getRepositories (@PathVariable String username) {
        return service.getRepositories(username);
    }
}
