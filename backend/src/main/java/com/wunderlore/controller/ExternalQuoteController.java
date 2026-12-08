package com.wunderlore.controller;

import com.wunderlore.lore.LoreCharacter;
import com.wunderlore.lore.LoreBacked;
import com.wunderlore.lore.LoreData;
import com.wunderlore.lore.LoreDataService;
import com.wunderlore.lore.LoreQuote;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;
import com.wunderlore.openapi.ServiceUnavailableResponse;

@Tag(name = "Catalog")
@RestController
@RequestMapping("/api/catalog")
@LoreBacked(unavailableDetail = ExternalQuoteController.UNAVAILABLE_DETAIL, failure = "Catalog quotes request failed")
public class ExternalQuoteController {

    // The detail LoreUnavailableAdvice sends for lore failures raised by this controller.
    static final String UNAVAILABLE_DETAIL = "Unable to load quotes right now";

    private final LoreDataService loreDataService;

    public ExternalQuoteController(LoreDataService loreDataService) {
        this.loreDataService = loreDataService;
    }

    @Operation(summary = "List quotes",
            description = "Returns a page of film quotes with the name of the character, in the same page format as The One API. A page past the end is empty.")
    @ApiResponse(responseCode = "200", description = "A page of quotes.")
    @ApiResponse(responseCode = "400", description = "page is below 1, or limit is outside 1 to 100. The body is the default Spring error, not a problem document.")
    @ServiceUnavailableResponse
    @GetMapping("/quotes")
    public CatalogQuotePage getQuotes(
            @Parameter(description = "Page number, starting at 1.") @RequestParam(defaultValue = "1") @Min(1) int page,
            @Parameter(description = "Quotes per page, 1 to 100.") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        LoreData data = loreDataService.getData();

        // Only the reduced public catalog is ever paginated; the full quote list is not reachable from here.
        return paginate(data.catalogQuotes(), data.charactersById(), page, limit);
    }

    // Slices the public catalog the same way The One API paginates quotes:
    // pages is at least 1, a page past the end returns an empty docs list,
    // and offset stays null because the request is page-based.
    private CatalogQuotePage paginate(
            List<LoreQuote> quotes,
            Map<String, LoreCharacter> charactersById,
            int page,
            int limit) {
        int total = quotes.size();
        int pages = Math.max(1, (total + limit - 1) / limit);

        // long avoids overflow when page is very large.
        long start = (long) (page - 1) * limit;
        List<CatalogQuote> docs = List.of();

        if (start < total) {
            int end = (int) Math.min(start + limit, total);
            docs = quotes.subList((int) start, end).stream()
                    .map(quote -> toCatalogQuote(quote, charactersById))
                    .toList();
        }

        return new CatalogQuotePage(docs, total, limit, null, page, pages);
    }

    // The name comes only from the loaded lore data; an unknown or missing
    // character id leaves characterName null rather than guessing one.
    private CatalogQuote toCatalogQuote(
            LoreQuote quote, Map<String, LoreCharacter> charactersById) {
        LoreCharacter character =
                quote.characterId() == null ? null : charactersById.get(quote.characterId());

        return new CatalogQuote(
                quote.id(),
                quote.dialog(),
                quote.movieId(),
                quote.characterId(),
                quote.alternateId(),
                character == null ? null : character.name());
    }
}
