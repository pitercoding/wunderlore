package com.wunderlore.openapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.tags.Tag;

// The general description of the OpenAPI document served at /v3/api-docs and shown in
// Swagger UI (/swagger-ui). Endpoints, parameters, request bodies and response schemas are read
// from the controllers; what cannot be read from the code (errors, summaries, tags) is written
// with annotations next to each endpoint.
@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI wunderloreOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wunderlore API")
                        .version("0.0.1")
                        .description("""
                                REST API of Wunderlore, an unofficial Tolkien fan project: five games, a quote \
                                catalog and a leaderboard.

                                The backend owns the rules and the correct answers: a client creates a game, \
                                asks for the current question, sends an answer and reads the result. A game is \
                                kept in memory for 30 minutes and is never stored; only a published \
                                leaderboard result is saved.

                                Errors are sent as `application/problem+json` (RFC 9457). Creating a game and \
                                publishing a result are rate limited and answer `429` with `Retry-After` when \
                                the limit is reached.

                                The service runs on a free plan, so the first request after a quiet period can \
                                take a minute while it wakes up.""")
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .addTagsItem(new Tag().name("Lore Challenge")
                        .description("A 10-question trivia match built from a curated question bank."))
                .addTagsItem(new Tag().name("Who Am I?")
                        .description("Guess a character from up to five clues."))
                .addTagsItem(new Tag().name("Where in Middle-earth")
                        .description("Place ten locations on an original map; the closer, the higher the score."))
                .addTagsItem(new Tag().name("Which Character Are You?")
                        .description("A personality quiz. It has no score and is not on the leaderboard."))
                .addTagsItem(new Tag().name("Who Said It?")
                        .description("Name the character who said a line: single rounds or a 10-question match."))
                .addTagsItem(new Tag().name("Leaderboard")
                        .description("Publish a finished game and read the best results of each game and division."))
                .addTagsItem(new Tag().name("Catalog")
                        .description("Quotes and books taken from The One API."))
                .addTagsItem(new Tag().name("Health")
                        .description("Liveness check."));
    }
}
