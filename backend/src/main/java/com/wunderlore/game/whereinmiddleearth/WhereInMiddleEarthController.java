package com.wunderlore.game.whereinmiddleearth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wunderlore.game.whereinmiddleearth.dto.AnswerRequest;
import com.wunderlore.game.whereinmiddleearth.dto.AnswerResponse;
import com.wunderlore.game.whereinmiddleearth.dto.CreateGameRequest;
import com.wunderlore.game.whereinmiddleearth.dto.ResultResponse;
import com.wunderlore.game.whereinmiddleearth.dto.RoundResponse;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.wunderlore.openapi.BadRequestResponse;
import com.wunderlore.openapi.ConflictResponse;
import com.wunderlore.openapi.NotFoundResponse;
import com.wunderlore.openapi.ServiceUnavailableResponse;
import com.wunderlore.openapi.TooManyRequestsResponse;
import com.wunderlore.openapi.UnprocessableResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

// Where in Middle-earth works from curated places in the project, not from The One API, so it has
// no @LoreBacked and never depends on the lore data being loaded. The backend owns the sequence
// and the answers: the client asks for the current round, answers it with a position on the map,
// and learns where the place really is only once that round is over.
@Tag(name = "Where in Middle-earth")
@RestController
@RequestMapping("/api/games/where-in-middle-earth/games")
public class WhereInMiddleEarthController {

    static final String INVALID_REQUEST_DETAIL = "Invalid request";

    private final WhereInMiddleEarthService service;
    private final WhereInMiddleEarthGameRegistry registry;

    public WhereInMiddleEarthController(
            WhereInMiddleEarthService service, WhereInMiddleEarthGameRegistry registry) {
        this.service = service;
        this.registry = registry;
    }

    @Operation(summary = "Start a game",
            description = "Starts a 10-place game for a difficulty and returns the first round.")
    @ApiResponse(responseCode = "200", description = "The new game and its first round.")
    @BadRequestResponse
    @UnprocessableResponse
    @TooManyRequestsResponse
    @ServiceUnavailableResponse
    @PostMapping
    public RoundResponse createGame(@Valid @RequestBody CreateGameRequest request) {
        String gameId = registry.register(service.createGame(request.difficulty()));

        return RoundResponse.from(gameId, registry.currentRound(gameId));
    }

    @Operation(summary = "Get the current round",
            description = "Returns the place to find. It never includes its position.")
    @ApiResponse(responseCode = "200", description = "The round waiting for an answer.")
    @NotFoundResponse
    @ConflictResponse
    @GetMapping("/{gameId}/round")
    public RoundResponse currentRound(@PathVariable String gameId) {
        return RoundResponse.from(gameId, registry.currentRound(gameId));
    }

    @Operation(summary = "Answer the current round",
            description = "Sends the clicked map position. The reply gives the distance, the accuracy band, the points and the real location.")
    @ApiResponse(responseCode = "200", description = "The result of the answer.")
    @BadRequestResponse
    @NotFoundResponse
    @ConflictResponse
    @PostMapping("/{gameId}/answer")
    public AnswerResponse answer(
            @PathVariable String gameId,
            @Valid @RequestBody AnswerRequest request) {
        return AnswerResponse.from(
                gameId,
                registry.answer(gameId, request.roundNumber(), request.x(), request.y()));
    }

    @Operation(summary = "Get the result of a finished game",
            description = "Returns the score and a summary of every round. It is only available once the game is finished.")
    @ApiResponse(responseCode = "200", description = "The final result of the game.")
    @NotFoundResponse
    @ConflictResponse
    @GetMapping("/{gameId}/result")
    public ResultResponse result(@PathVariable String gameId) {
        return ResultResponse.from(gameId, registry.result(gameId));
    }

    @ExceptionHandler(WhereInMiddleEarthException.class)
    public ProblemDetail handleGame(WhereInMiddleEarthException exception) {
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
