package com.example.githubproxy;

public record GithubBranchDto(
        String name,
        GithubCommitDto commit
) {
}
