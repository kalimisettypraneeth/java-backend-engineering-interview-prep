# Enable the study site on GitHub Pages

1. Open [Settings → Pages](https://github.com/kalimisettypraneeth/java-backend-engineering-interview-prep/settings/pages).
2. Under **Build and deployment**, choose **Deploy from a branch**.
3. Choose **master** and **/docs**, then **Save**.
4. Wait for the **pages build and deployment** workflow in Actions to succeed.
5. Open https://kalimisettypraneeth.github.io/java-backend-engineering-interview-prep/ and follow the Day 1, roadmap and progress links.

The address above is the expected address; deployment is not yet enabled or verified.

## Content and maintenance

The docs/ folder contains a copy of all currently available study content, plus the Jekyll reading layout. Original study files and progress are preserved. The current Day 1 is the original starter; the expanded lesson from the preceding chat is not present in the accessible source and has not been imported.

For every new lesson, keep the original daily-lessons/week-NN/day-NN/ files and mirror them under docs/daily-lessons/week-NN/day-NN/. Copy all supporting chapters, diagrams, examples, exercises, quiz, answers, references and checklists. Update both root README.md and docs/README.md with lesson links. Mirror progress only from learner-confirmed updates. The site sidebar automatically discovers lesson README files.

The docs/_config.yml and docs/_layouts/study.html provide responsive reading, heading navigation, syntax highlighting, print styling and Mermaid rendering. Relative Markdown links are rewritten by Jekyll. Java source remains available as files.

Publish public synthetic content only. Never include employer/customer content or credentials. After future commits, verify the Pages workflow and live lesson URL before reporting publication.
