import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import PageShell from "@/components/PageShell/PageShell";
import SkipLink, { MAIN_CONTENT_ID } from "./SkipLink";

describe("SkipLink", () => {
    it("points at the id the page's main landmark carries", () => {
        render(
            <>
                <SkipLink />
                <PageShell>content</PageShell>
            </>,
        );

        const link = screen.getByRole("link", { name: "Skip to main content" });

        expect(link).toHaveAttribute("href", `#${MAIN_CONTENT_ID}`);
        expect(screen.getByRole("main")).toHaveAttribute("id", MAIN_CONTENT_ID);
    });
});
