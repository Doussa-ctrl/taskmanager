package com.taskmanager.taskmanager.service;




import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GithubEmailService {

    private final OAuth2AuthorizedClientService authorizedClientService;
    

   private final RestClient restClient;

public GithubEmailService(
        OAuth2AuthorizedClientService authorizedClientService) {

    this.authorizedClientService = authorizedClientService;
    this.restClient = RestClient.create();
}

    public String getPrimaryEmail(String principalName) {

        OAuth2AuthorizedClient client =
            authorizedClientService.loadAuthorizedClient(
                "github", principalName
            );

        if (client == null) {
            return null;
        }

        String accessToken =
            client.getAccessToken().getTokenValue();

        List<GithubEmail> emails = restClient.get()
            .uri("https://api.github.com/user/emails")
            .header("Authorization", "Bearer " + accessToken)
            .header("Accept", "application/vnd.github+json")
            .retrieve()
            .body(new ParameterizedTypeReference<List<GithubEmail>>() {});

        if (emails == null) {
            return null;
        }

        return emails.stream()
            .filter(e -> e.primary() && e.verified())
            .map(GithubEmail::email)
            .findFirst()
            .orElse(null);
    }

    public record GithubEmail(
        String email,
        boolean primary,
        boolean verified
    ) {}
}
