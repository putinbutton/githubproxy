package com.example.githubproxy;

public record Branch(
        String name,
        String lastCommitSha
) {
}
