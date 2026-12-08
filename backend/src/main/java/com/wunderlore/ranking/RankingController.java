package com.wunderlore.ranking;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wunderlore.ranking.dto.LeaderboardResponse;
import com.wunderlore.ranking.dto.OverviewResponse;
import com.wunderlore.ranking.dto.PublishRequest;
import com.wunderlore.ranking.dto.PublishedEntryResponse;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import com.wunderlore.openapi.BadRequestResponse;
import com.wunderlore.openapi.ConflictResponse;
import com.wunderlore.openapi.NotFoundResponse;
import com.wunderlore.openapi.ServiceUnavailableResponse;
import com.wunderlore.openapi.TooManyRequestsResponse;

// The global leaderboard: publishing the result of a finished game and reading the best results.
@Tag(name = "Leaderboard")
@RestController
@RequestMapping("/api/ranking")
public class RankingController {

    static final String INVALID_REQUEST_DETAIL = "Invalid request";

    private final RankingService service;

    public RankingController(RankingService service) {
        this.service = service;
    }

    // 201 when the entry was just created, 200 when the game had already been published.
    @Operation(summary = "Publish a finished game",
            description = "Publishes a finished game under a nickname. The score is read from the game kept by the backend, never from the request. Answers 201 for a new entry and 200 when the game had already been published. Available only while the database is enabled.")
    @ApiResponse(responseCode = "201", description = "The result was published.")
    @ApiResponse(responseCode = "200", description = "The game had already been published; the existing entry is returned.")
    @BadRequestResponse
    @NotFoundResponse
    @ConflictResponse
    @TooManyRequestsResponse
    @ServiceUnavailableResponse
    @PostMapping("/entries")
    public ResponseEntity<PublishedEntryResponse> publish(@Valid @RequestBody PublishRequest request) {
        RankingService.Published published = service.publish(
                request.gameType(), request.gameId(), request.nickname());

        return ResponseEntity
                .status(published.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(PublishedEntryResponse.from(published.entry(), !published.created()));
    }

    // game: slug of one game (lore-challenge, who-am-i, where-in-middle-earth, who-said-it).
    // division: slug of one of its divisions (easy, medium, hard; standard for who-said-it). Both
    // are required; they are declared optional here only so that a missing one is answered by the
    // service with the same 400 as an unknown one.
    @Operation(summary = "Get the top results of one division",
            description = "Returns the best results of one division of one game, best first. Equal percentages share a position. Shows at most the first 50 results.")
    @ApiResponse(responseCode = "200", description = "The best results of the division.")
    @BadRequestResponse
    @ServiceUnavailableResponse
    @GetMapping
    public LeaderboardResponse leaderboard(
            @Parameter(description = "Game slug: lore-challenge, who-am-i, where-in-middle-earth or who-said-it.", required = true)
            @RequestParam(required = false) String game,
            @Parameter(description = "Division slug: easy, medium or hard; standard for who-said-it.", required = true)
            @RequestParam(required = false) String division) {
        return LeaderboardResponse.from(game, division, service.top(game, division));
    }

    // The first places of every division of every game, grouped and never combined.
    @Operation(summary = "Get the first places of every division",
            description = "Returns the first places of each division of each game, never combined across games.")
    @ApiResponse(responseCode = "200", description = "The first places of every division.")
    @ServiceUnavailableResponse
    @GetMapping("/overview")
    public OverviewResponse overview() {
        return OverviewResponse.from(service.overview());
    }

    @ExceptionHandler(RankingException.class)
    public ProblemDetail handleRanking(RankingException exception) {
        return ProblemDetail.forStatusAndDetail(
                exception.reason().status(),
                exception.reason().detail());
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class
    })
    public ProblemDetail handleInvalidRequest(Exception exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, INVALID_REQUEST_DETAIL);
    }
}
