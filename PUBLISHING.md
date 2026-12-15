# Publishing the study site

Enable GitHub Pages in Settings → Pages: Deploy from a branch → master → /docs → Save.

Expected address: https://kalimisettypraneeth.github.io/java-backend-engineering-interview-prep/

All content, examples, progress, layout, scripts and build configuration belong in docs/. Only this guide and the repository overview belong outside docs/. Do not maintain mirrored lesson trees.

## Daily publishing

Read docs/README.md, docs/STUDY-ROADMAP.md, docs/PROGRESS.md and existing lesson files before editing. Write the next weekday lesson under docs/daily-lessons/week-NN/day-NN/. Include in-depth chapters, compilable examples, exercises, separate explained solutions, DSA reasoning, quiz, references and checklist. Link from docs/README.md. The sidebar discovers lesson README files automatically.

Use the shared study layout and working browser interactions where they clarify the lesson. Save browser checklist state locally and do not infer learner completion from publication or quiz scores. Preserve user edits; only update repository progress after learner confirmation.

Commit daily lessons to master without force-pushing. Verify the Pages workflow and actual live lesson URL before claiming deployment. If unavailable, report the actual commit and repository link with a clear deployment status. The user controls initial Pages activation.

Day 1 includes the complete supplied reading text, retained verbatim as source.txt. Missing interactive panels in that pasted export were reconstructed in the reader; explained answers are in expanded-solutions.md. Existing examples are preserved. The old short starter is superseded by the complete lesson and remains recoverable in Git history.

Use public synthetic material only. Never publish credentials, employer code or real customer data.

