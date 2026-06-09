package com.example.githubproxy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Arrays;
import java.util.List;

@Component
public class GithubClient {

    private final RestClient restClient;

    GithubClient(@Value("${github.api-url}") String githubApiUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(githubApiUrl)
                .build();
    }

    List<GithubRepositoryDto> getUserRepositories(String username) {
        try{
            GithubRepositoryDto[] repositories = restClient.get()
                    .uri("/users/{username}/repos", username)
                    .retrieve()
                    .body(GithubRepositoryDto[].class);

            return Arrays.asList(repositories);
        } catch (RestClientResponseException e) {
            if(e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new NotFoundException(username);
            }

            throw e;
        }
    }

    List<GithubBranchDto> getRepositoryBranches(String owner, String repositoryName) {
        GithubBranchDto[] branches = restClient.get()
                .uri("/repos/{owner}/{repositoryName}/branches", owner, repositoryName)
                .retrieve()
                .body(GithubBranchDto[].class);

        return Arrays.asList(branches);
    }
}
