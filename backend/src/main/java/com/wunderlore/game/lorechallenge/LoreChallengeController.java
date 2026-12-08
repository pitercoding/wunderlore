package com.wunderlore.game.lorechallenge;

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

import com.wunderlore.game.lorechallenge.dto.AnswerRequest;
import com.wunderlore.game.lorechallenge.dto.AnswerResponse;
import com.wunderlore.game.lorechallenge.dto.CreateMatchRequest;
import com.wunderlore.game.lorechallenge.dto.MatchQuestionResponse;
import com.wunderlore.game.lorechallenge.dto.ResultResponse;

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

// Lore Challenge works from curated questions in the project, not from The One API, so it has
// no @LoreBacked and never depends on the lore data being loaded. The backend owns the
// sequence: the client asks for the current question, answers it, and only then is the next
// one served.
@Tag(name = "Lore Challenge")
@RestController
@RequestMapping("/api/games/lore-challenge/matches")
public class LoreChallengeController {

    static final String INVALID_REQUEST_DETAIL = "Invalid request";

    private final LoreChallengeService service;
    private final LoreChallengeMatchRegistry registry;

    public LoreChallengeController(LoreChallengeService service, LoreChallengeMatchRegistry registry) {
        this.service = service;
        this.registry = registry;
    }

    @Operation(summary = "Start a match",
            description = "Starts a 10-question match for a category and a difficulty and returns the first question.")
    @ApiResponse(responseCode = "200", description = "The new match and its first question.")
    @BadRequestResponse
    @UnprocessableResponse
    @TooManyRequestsResponse
    @ServiceUnavailableResponse
    @PostMapping
    public MatchQuestionResponse createMatch(@Valid @RequestBody CreateMatchRequest request) {
        LoreChallengeMatch match = service.createMatch(request.selectedCategory(), request.difficulty());
        String matchId = registry.register(match);

        return MatchQuestionResponse.from(matchId, registry.currentQuestion(matchId));
    }

    @Operation(summary = "Get the current question",
            description = "Returns the question waiting for an answer. It never includes the correct option.")
    @ApiResponse(responseCode = "200", description = "The question waiting for an answer.")
    @NotFoundResponse
    @ConflictResponse
    @GetMapping("/{matchId}/question")
    public MatchQuestionResponse currentQuestion(@PathVariable String matchId) {
        return MatchQuestionResponse.from(matchId, registry.currentQuestion(matchId));
    }

    @Operation(summary = "Answer the current question",
            description = "Sends the chosen option for the current question. The reply says whether it was correct, gives the correct option and an explanation, and the score so far. Ask for the next question afterwards.")
    @ApiResponse(responseCode = "200", description = "The result of the answer.")
    @BadRequestResponse
    @NotFoundResponse
    @ConflictResponse
    @PostMapping("/{matchId}/answer")
    public AnswerResponse answer(
            @PathVariable String matchId,
            @Valid @RequestBody AnswerRequest request) {
        return AnswerResponse.from(
                matchId,
                registry.answer(matchId, request.questionId(), request.optionId()));
    }

    @Operation(summary = "Get the result of a finished match",
            description = "Returns the score and the review of every question. It is only available once the match is finished.")
    @ApiResponse(responseCode = "200", description = "The final result of the match.")
    @NotFoundResponse
    @ConflictResponse
    @GetMapping("/{matchId}/result")
    public ResultResponse result(@PathVariable String matchId) {
        return ResultResponse.from(matchId, registry.result(matchId));
    }

    @ExceptionHandler(LoreChallengeException.class)
    public ProblemDetail handleLoreChallenge(LoreChallengeException exception) {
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
