package com.example.githubproxy;

public record GithubRepositoryDto(
        String name,
        boolean fork,
        GithubOwnerDto owner
) {
}
