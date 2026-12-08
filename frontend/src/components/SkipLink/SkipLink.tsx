import styles from "./SkipLink.module.css";

// The id every page gives its <main> landmark, so the skip link below can point at it.
export const MAIN_CONTENT_ID = "main-content";

// The first focusable element of every page: it stays out of sight until a keyboard user reaches
// it, then lets them jump over the site navigation straight to the content.
export default function SkipLink() {
    return (
        <a href={`#${MAIN_CONTENT_ID}`} className={styles.skipLink}>
            Skip to main content
        </a>
    );
}
