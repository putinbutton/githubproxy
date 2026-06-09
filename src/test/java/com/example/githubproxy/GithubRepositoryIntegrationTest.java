package com.example.githubproxy;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GithubRepositoryIntegrationTest {

    private static final WireMockServer wireMockServer = new WireMockServer(0);

    @LocalServerPort
    private int port;

    @BeforeAll
    static void startWiredMock() {
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api-url", wireMockServer::baseUrl);
    }

    @Test
    void shouldReturnNotForkRepositoriesWithBranches() {
        stubFor(get(urlEqualTo("/users/octocat/repos"))
                .willReturn(aResponse()
                .withHeader("Content-Type", "application/json")
                .withBody("""
                        [ 
                         { 
                          "name": "first-repository",
                           "fork": false,
                           "owner": {
                             "login": "octocat"
                             }
                            },
                            {
                             "name": "forked-repository",
                              "fork": true,
                              "owner": {
                               "login": "octocat"
                               }
                              }
                             ]
                             """)));

        stubFor(get(urlEqualTo("/repos/octocat/first-repository/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                    {
                                        "name": "main",
                                        "commit": {
                                            "sha": "abc123"
                                        }
                                    },
                                    {
                                        "name": "develop",
                                        "commit": {
                                            "sha": "def456"
                                        }
                                    }
                                ]
                                """)));
        ResponseEntity<Repository[]> response = restClient().get()
                .uri("/users/octocat/repositories")
                .retrieve()
                .toEntity(Repository[].class);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).containsExactly(
                new Repository(
                        "first-repository",
                        "octocat",
                        List.of(
                                new Branch("main", "abc123"),
                                new Branch("develop", "def456")
                        )
                )
        );

    }

    @Test
    void shouldReturn404WhenGithubUserDoesNotExist() {
        stubFor(get(urlEqualTo("/users/unknown/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                    {
                                      "message": "Not Found"
                                    }
                                    """)));

        ResponseEntity<ErrorResponse> response = restClient().get()
                .uri("/users/unknown/repositories")
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, clientResponse) -> {
                })
                .toEntity(ErrorResponse.class);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isEqualTo(
                new ErrorResponse(404, "Github user 'unknown' was not found")
        );
    }

    private RestClient restClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:%d".formatted(port))
                .build();
    }
}
