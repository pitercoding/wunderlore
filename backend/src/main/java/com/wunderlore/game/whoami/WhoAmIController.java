package com.wunderlore.game.whoami;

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

import com.wunderlore.game.whoami.dto.AnswerRequest;
import com.wunderlore.game.whoami.dto.AnswerResponse;
import com.wunderlore.game.whoami.dto.CreateGameRequest;
import com.wunderlore.game.whoami.dto.ResultResponse;
import com.wunderlore.game.whoami.dto.RoundResponse;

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

// Who Am I? works from curated characters in the project, not from The One API, so it has no
// @LoreBacked and never depends on the lore data being loaded. The backend owns the sequence and
// the answers: the client asks for the current round, answers its current clue, and learns who
// the character was only once the round is over.
@Tag(name = "Who Am I?")
@RestController
@RequestMapping("/api/games/who-am-i/games")
public class WhoAmIController {

    static final String INVALID_REQUEST_DETAIL = "Invalid request";

    private final WhoAmIService service;
    private final WhoAmIGameRegistry registry;

    public WhoAmIController(WhoAmIService service, WhoAmIGameRegistry registry) {
        this.service = service;
        this.registry = registry;
    }

    @Operation(summary = "Start a game",
            description = "Starts a 10-round game for a difficulty and returns the first round with its first clue.")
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
            description = "Returns the clues revealed so far and the four options. It never includes the character.")
    @ApiResponse(responseCode = "200", description = "The round waiting for an answer.")
    @NotFoundResponse
    @ConflictResponse
    @GetMapping("/{gameId}/round")
    public RoundResponse currentRound(@PathVariable String gameId) {
        return RoundResponse.from(gameId, registry.currentRound(gameId));
    }

    @Operation(summary = "Answer the current clue",
            description = "Sends the chosen option for the current clue. A wrong answer reveals the next clue; a correct one, or the fifth wrong one, ends the round and reveals the character.")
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
                registry.answer(
                        gameId, request.roundNumber(), request.clueNumber(), request.optionId()));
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

    @ExceptionHandler(WhoAmIException.class)
    public ProblemDetail handleWhoAmI(WhoAmIException exception) {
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
