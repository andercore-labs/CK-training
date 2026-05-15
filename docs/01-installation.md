# 01 — Installation

## Prerequisites

| Tool | Minimum version | Check |
|------|----------------|-------|
| Node.js | 20 | `node --version` |
| Java | 21 | `java --version` |
| Maven wrapper | bundled in each challenge | `./mvnw --version` |
| Git | any | `git --version` |

---

## 1. Install Claude Code CLI

```bash
npm install -g @anthropic-ai/claude-code
claude --version
```

If you get a permission error on macOS:
```bash
sudo npm install -g @anthropic-ai/claude-code
```

---

## 2. Authenticate

```bash
claude
```

On first run, Claude Code opens a browser for authentication. Sign in with your Anthropic account (or your company SSO if configured).

After authentication you will see the Claude Code prompt `>`.

---

## 3. Install Claude's Kitchen

Claude's Kitchen is the plugin layer that provides domain-aware skills. Install it from within the Claude Code CLI:

```
/skills-development:plugin-refresh-recipe
```

This fetches and caches all available skills from the kitchen registry.

> If `/skills-development:plugin-refresh-recipe` is not recognised, run:
> ```
> /help
> ```
> and look for the plugin installation instructions under "Skills".

---

## 4. Verify Available Skills

After installation, type `/` in the Claude Code prompt and press Tab. You should see a list that includes:

```
/plan:planning-recipe
/java-services:production-code-recipe
/java-services:test-code-recipe
/typescript-services:production-code-recipe
/typescript-services:test-code-recipe
/workflows:github-recipe
/workflows:jira-recipe
```

If any of these are missing, re-run `plugin-refresh-recipe`.

---

## 5. Configure Jira (required for the challenges)

The challenges reference real Jira tickets in the `CKT` project. Set up your Jira credentials:

```bash
# Find claudes-kitchen directory
ls ~/code/claudes-kitchen/.env.example

# Copy and fill in credentials
cp ~/code/claudes-kitchen/.env.example ~/code/claudes-kitchen/.env
```

Edit `.env`:
```
JIRA_EMAIL=your.email@andercore.com
JIRA_API_TOKEN=your-atlassian-api-token
JIRA_BASE_URL=https://impetusde.atlassian.net
```

Generate an API token at: https://id.atlassian.com/manage-profile/security/api-tokens

---

## 6. Clone This Repo

```bash
git clone <repo-url> CK-training
cd CK-training
```

---

## 7. Verify Each Challenge Stack

**Java challenges:**
```bash
cd challenges/01-java-feature
./mvnw test     # should pass 2 tests
```

**Frontend challenges:**
```bash
cd challenges/03-frontend-feature
npm install
npm test        # should pass
```

If you're missing Java or Node, installation guides:
- Java 21: https://adoptium.net
- Node 20: https://nodejs.org

---

## Next Step

→ [02 — Kitchen vs Claude Standalone](02-kitchen-vs-standalone.md)
