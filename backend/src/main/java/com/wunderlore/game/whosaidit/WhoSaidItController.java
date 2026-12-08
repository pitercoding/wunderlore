package com.wunderlore.game.whosaidit;


import com.wunderlore.lore.LoreBacked;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.wunderlore.openapi.BadRequestResponse;
import com.wunderlore.openapi.ConflictResponse;
import com.wunderlore.openapi.NotFoundResponse;
import com.wunderlore.openapi.ServiceUnavailableResponse;
import com.wunderlore.openapi.TooManyRequestsResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@Tag(name = "Who Said It?")
@RestController
@RequestMapping("/api/games/who-said-it/rounds")
@LoreBacked(unavailableDetail = WhoSaidItController.ROUND_UNAVAILABLE_DETAIL, failure = "Game round generation failed")
public class WhoSaidItController {

        private static final Logger log = LoggerFactory.getLogger(WhoSaidItController.class);

        // Also the detail LoreUnavailableAdvice sends for lore failures raised by this
        // controller.
        public static final String ROUND_UNAVAILABLE_DETAIL = "Unable to generate a game round right now";

        private final WhoSaidItService whoSaidItService;
        private final WhoSaidItRoundRegistry roundRegistry;

        public WhoSaidItController(
                        WhoSaidItService whoSaidItService,
                        WhoSaidItRoundRegistry roundRegistry) {
                this.whoSaidItService = whoSaidItService;
                this.roundRegistry = roundRegistry;
        }

        @Operation(summary = "Create a single round",
                description = "Creates one round: a quote and its character options.")
        @ApiResponse(responseCode = "200", description = "The new round.")
        @TooManyRequestsResponse
        @ServiceUnavailableResponse
        @PostMapping
        public WhoSaidItRoundResponse createRound() {
                WhoSaidItRound round = whoSaidItService.generateRound();
                String roundId = roundRegistry.register(round);

                return WhoSaidItRoundResponse.from(roundId, round);
        }

        @Operation(summary = "Answer a single round",
                description = "Sends the chosen character. A round can be answered once and expires after 10 minutes.")
        @ApiResponse(responseCode = "200", description = "The result of the answer.")
        @BadRequestResponse
        @NotFoundResponse
        @ConflictResponse
        @PostMapping("/{roundId}/answer")
        public WhoSaidItAnswerResponse answer(
                        @PathVariable String roundId,
                        @Valid @RequestBody WhoSaidItAnswerRequest request) {
                return roundRegistry.answer(roundId, request.characterId());
        }

        // Lore and upstream failures are handled by LoreUnavailableAdvice; this one is
        // specific
        // to rounds: WhoSaidItService raises it when the loaded data cannot form a
        // round.
        @ExceptionHandler(WhoSaidItInsufficientDataException.class)
        public ProblemDetail handleInsufficientData(WhoSaidItInsufficientDataException exception) {
                // Not logged anywhere else, and raised with fixed messages.
                log.warn("Game round generation failed: {}: {}",
                                exception.getClass().getName(), exception.getMessage());

                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                ROUND_UNAVAILABLE_DETAIL);
        }

        @ExceptionHandler({
                        MethodArgumentNotValidException.class,
                        HttpMessageNotReadableException.class
        })
        public ProblemDetail handleInvalidAnswerRequest(Exception exception) {
                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST,
                                "Invalid answer request");
        }

        @ExceptionHandler(WhoSaidItInvalidCharacterOptionException.class)
        public ProblemDetail handleInvalidCharacterOption(
                        WhoSaidItInvalidCharacterOptionException exception) {
                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST,
                                exception.getMessage());
        }

        @ExceptionHandler(WhoSaidItRoundNotFoundException.class)
        public ProblemDetail handleRoundNotFound(
                        WhoSaidItRoundNotFoundException exception) {
                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.NOT_FOUND,
                                exception.getMessage());
        }

        @ExceptionHandler(WhoSaidItRoundAlreadyAnsweredException.class)
        public ProblemDetail handleRoundAlreadyAnswered(
                        WhoSaidItRoundAlreadyAnsweredException exception) {
                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.CONFLICT,
                                exception.getMessage());
        }

        @ExceptionHandler(WhoSaidItRoundCapacityExceededException.class)
        public ProblemDetail handleRoundCapacityExceeded(
                        WhoSaidItRoundCapacityExceededException exception) {
                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "Too many active rounds, try again later");
        }
}
