package com.example.githubproxy;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GithubRepositoryService {

    private final GithubClient githubClient;

    GithubRepositoryService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<Repository> getRepositories(String username) {
        return githubClient.getUserRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .map(this::toRepository)
                .toList();
    }

    private Repository toRepository (GithubRepositoryDto githubRepository) {
        List<Branch> branches = githubClient.getRepositoryBranches(
                githubRepository.owner().login(),
                githubRepository.name()
        ).stream()
                .map(this::toBranch)
                .toList();

        return new Repository(
                githubRepository.name(),
                githubRepository.owner().login(),
                branches
        );
    }

    private Branch toBranch (GithubBranchDto githubBranch) {
        return new Branch(
                githubBranch.name(),
                githubBranch.commit().sha()
        );
    }
}
