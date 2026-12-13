# Git branching workflow

Use real, focused commits for the work performed. Do not create fake commits or backdate history. The recommended model keeps `main` stable and uses `develop` as the integration branch.

## Permanent branches

- `main`: stable submission branch.
- `develop`: integration branch for completed work before it is promoted to `main`.

## Four supporting branch types

These are the four likely working branch categories discussed in training; confirm the exact fourth category with the trainer if their classroom convention differs.

- `feature/<short-description>`: new capability, e.g. `feature/document-upload`.
- `bugfix/<short-description>`: correction to existing behavior, e.g. `bugfix/reject-unapproved-download`.
- `hotfix/<short-description>`: urgent correction to a submitted/released version, e.g. `hotfix/jwt-cookie-validation`.
- `release/<version>`: final stabilization for a submission, e.g. `release/1.0.0`.

## Suggested first-time setup

After creating the empty GitHub repository `document-access-control-app`, extract this project folder and open a terminal in it:

```bash
git init
git branch -M main
git add .
git commit -m "chore: initialize document access control backend"
git remote add origin https://github.com/<your-github-username>/document-access-control-app.git
git push -u origin main

git switch -c develop
git push -u origin develop
```

## Working on a feature

```bash
git switch develop
git pull origin develop
git switch -c feature/document-access-requests
# implement and test the feature
git add .
git commit -m "feat: add document access requests"
git push -u origin feature/document-access-requests
```

Open a pull request from the feature branch into `develop`. After review and successful tests, merge it.

## Bugfix / hotfix / release examples

```bash
# Normal bugfix from develop
git switch develop
git switch -c bugfix/download-approval-check

# Urgent fix from main
git switch main
git switch -c hotfix/reject-unapproved-download

# Stabilize a submission from develop
git switch develop
git switch -c release/1.0.0
```

Commit only the actual changes made on each branch. Merge via pull requests where possible. Once release verification passes, merge `release/1.0.0` into `main` and back into `develop`.

## Important

Uploading a ZIP through GitHub's web interface adds files to one selected branch; it does not create the other branches or reproduce local commit history. Create branches through GitHub's **Branches** page or Git commands, and make commits on the branch where the corresponding work actually happens.
