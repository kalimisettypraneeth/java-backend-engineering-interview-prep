# Study site publishing

The existing Markdown lessons remain the source of truth. GitHub Pages builds the site with Jekyll, including automatic lesson navigation, heading navigation, code formatting, responsive reading, print styles and Mermaid diagrams.

## One-time Pages setup

In repository Settings → Pages, select **Deploy from a branch**, **master**, **/(root)** and Save. Wait for the Pages build to succeed.

Expected address after successful deployment:
https://kalimisettypraneeth.github.io/java-backend-engineering-interview-prep/

This address is not evidence that deployment succeeded. Verify the Actions Pages build and open the live site before reporting publication.

## Future lessons

1. Read README.md, STUDY-ROADMAP.md, PROGRESS.md and the current lesson before editing.
2. Store a lesson in daily-lessons/week-NN/day-NN/README.md and link concepts.md, exercises.md, solutions.md, interview-questions.md and examples as applicable.
3. Use relative Markdown links. The Pages relative-links plugin rewrites them to generated pages. Java source files remain downloadable.
4. Navigation discovers each lesson README automatically. Link the lesson from the root README as well.
5. Preserve user edits and never infer learner completion.
6. Commit to master without force-pushing. Verify the build and live lesson URL.
7. Publish only public synthetic content. Do not include credentials or employer/customer material.

## Day 1 source status

The repository contains the original short Day 1 starter. The expanded lesson from the referenced ChatGPT chat was not retrievable through the chat reader (only content-reference markers were returned). Do not label the starter as the complete expanded lesson. Import that lesson when its text is available, preserving all chapters, examples, diagrams, DSA, quiz, answers, references and checklist.

## Local preview

With a supported Ruby installation: bundle install, then bundle exec jekyll serve --baseurl /java-backend-engineering-interview-prep.
