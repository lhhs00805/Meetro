# Contributing to Meetro

Thank you for your interest in Meetro! 🚇
Everyone is welcome to contribute, even if you have never contributed to open source before.

Please read our [Code of Conduct](CODE_OF_CONDUCT.md) before you start.

---

## Ways to contribute

| What you can do | Need Java? | Good first contribution? |
| --- | --- | --- |
| Add or update **facility data** for a station | No | ✅ Yes |
| Add a **subway line** | No | ✅ Yes |
| Report a **bug** or suggest an idea | No | ✅ Yes |
| Improve **documentation** (README, this guide) | No | ✅ Yes |
| Fix a bug or add a **feature** | Yes | After your first PR |

---

## How we work

We follow this flow for every change:

```
Issue → Branch → Commit → Pull Request → Review → Merge → Done
```

### Team review rules

These are the rules our team agreed on.

1. Before starting any work, **create an issue and assign a person** to it.
2. Develop each feature on a **separate branch**.
3. **Run the tests** (`mvn test`) after writing code.
4. Open a **pull request** and link the related issue.
5. **At least one other team member** must approve the PR before it is merged. You cannot approve your own PR.
6. If changes are requested, update the PR and ask the reviewer to check again.
7. After the review is approved, **merge** the PR and **close the issue**.
8. Move the task to **Done** on our GitHub Projects board.

#### Who reviews whom

We take turns so that everyone gains experience reviewing:

| PR author | Reviewer |
| --- | --- |
| Yoo Myeongju (@yoomyeongju0113) | Lim Hyunseo (@lhhs00805) |
| Lim Hyunseo (@lhhs00805) | Jeon Hajin (@jeonhajinn) |
| Jeon Hajin (@jeonhajinn) | Yoo Myeongju (@yoomyeongju0113) |

If the assigned reviewer is not available, the other team member can review instead.

#### What the reviewer checks

- [ ] Does the PR meet every **acceptance criterion** in the linked issue?
- [ ] Does `mvn test` pass? (Pull the branch and run it yourself.)
- [ ] Can you read and understand the code? Are the names clear?
- [ ] Does the PR change only files within the issue's scope?
- [ ] If AI was used, does the PR include the AI-use note?

In your review comment, **write what you checked**, not only "LGTM".
Example: *"I counted the stops from City Hall to Gangnam by hand and the BFS result matches. Tests pass on my computer."*

#### Review time

Please review within **72 hours** after the PR is opened. If you cannot, tell the team in our group chat.

#### When we disagree

1. Explain your reasons in the PR comments and discuss.
2. If we still cannot agree, the three of us decide together.
3. Record the decision and the reason in the issue.

#### AI reviews

AI review tools may be used as **extra input only**. An AI's "no issues found" does **not** replace a human approval. If you used AI to help your review, say so in your review comment.

### 1. Start with an issue

- Look at the [Issues](../../issues) tab first. Issues labeled `good first issue` are a great place to start.
- If you want to work on an issue, leave a comment like *"I'd like to work on this."* so others know.
- If your idea or bug is not listed, open a new issue and describe it.
- Our tasks are tracked on the **Meetro Development** board (GitHub Projects) with five columns:
  **Backlog → Ready → In progress → In review → Done**.

### 2. Create a branch

Do not work directly on the `main` branch. Create a new branch with one of these names:

| Type | Branch name example |
| --- | --- |
| New feature | `feature/purpose-filter` |
| Bug fix | `fix/station-name-input` |
| Data | `data/hongik-univ-facilities` |
| Documentation | `docs/update-readme` |

### 3. Commit your changes

- Keep each commit small and focused on one thing.
- Write commit messages in English, starting with a verb:
  - ✅ `Add facility data for Hongik Univ.`
  - ✅ `Fix BFS distance for circular lines`
  - ❌ `update`, `asdf`, `final final`

### 4. Open a pull request (PR)

- Fill in the PR template.
- Link the issue by writing `Closes #issue-number` in the PR description.
- Keep each PR small. One PR should solve one issue.
- Move the task to **In review** on the board.

### 5. Review

- Every PR needs **at least 1 approval** from another team member before it is merged.
- You cannot approve your own PR.
- Reviewers should check: Does it work? Is it easy to understand? Are there tests?
- Be kind and specific in reviews. Suggest, don't command. ("Could we rename this to...?")
- After the review, update your PR and reply to each comment.

### 6. Merge

- The PR author merges after approval and after all tests pass.
- Check that the linked issue is closed, and move the task to **Done**.
- Delete the branch after merging.

---

## Adding facility data (no Java needed!)

This is the easiest way to contribute. Facility files are in `data/facilities/`.

### Step by step

1. Copy an existing file, for example `data/facilities/gangnam.json`.
2. Rename it with the station's name (see [Station and file names](#station-and-file-names)), e.g. `hongik-univ.json`.
3. Fill in the information:

```json
{
  "station": "Gangnam",
  "updated": "2026-11",
  "source": "Naver Map search within 700m of the station, checked 2026-11-19",
  "facilities": { "food": 5, "cafe": 5, "movie": 4, "karaoke": 5, "study": 5, "walk": 2 },
  "places": []
}
```

4. Open a PR with the title `Add facility data for <station name>`.

### How to score facilities (0–5)

Count the places within **700m (about a 10-minute walk)** of the station with a map app search. We use Naver Map. Map search results are not exact (ads, closed places), so the ranges get wider for higher scores.

| Score | food, cafe | karaoke, study | movie (theaters) |
| --- | --- | --- | --- |
| 0 | 0 | 0 | 0 |
| 1 | 1–3 | 1 | – |
| 2 | 4–8 | 2–3 | – |
| 3 | 9–15 | 4–6 | 1 |
| 4 | 16–30 | 7–10 | 2 |
| 5 | 31+ | 11+ | 3+ |

For `movie`, one theater is already enough for the purpose, so it starts from 3.

`walk` is based on what kind of place is near the station:

| Score | walk |
| --- | --- |
| 0 | No park or walking path |
| 1 | One small park |
| 2 | Two or more small parks |
| 3 | One large park or a stream walking path |
| 4 | Both a large park and a stream walking path |
| 5 | A Han River park or a large park (e.g. Seoul Forest, Olympic Park) |

These are the rules used for the current hand-collected data (#10). In #20, we are working on calculating the scores from public data: food, cafe, karaoke, and study with a collection tool, and movie and walk with separate code. This section will be updated when those PRs are merged.

### Rules for facility data

- Use the purpose keys exactly: `food`, `cafe`, `movie`, `karaoke`, `study`, `walk`.
- Write a `"source"`: the map app or data you used, the search area, and the date you checked.
- Update `"updated"` to the year and month you checked (e.g. `"2026-11"`).
- Leave `"places"` as `[]` for now.
- Only add information you checked yourself. **Do not copy text, reviews, or photos from map services or other websites.**

### Station and file names

These rules were decided in #6.

- **Station names:** use the official English names on the Seoul Metro map.
  - Remove sub-names in parentheses: "Jamsil(Songpa-gu Office)" → `Jamsil`
  - Keep number readings that are part of the name: `Euljiro 3(sam)-ga`
  - Use exactly the same name in every file. A transfer station is recognized when two lines use the same name.
- **File names:** made from the station name in four steps, so a file name has only lowercase letters, numbers, and hyphens.
  1. Remove the part in parentheses.
  2. Change all letters to lowercase.
  3. Change every space or symbol (`.`, `'`, `&`, `-`) to a hyphen. Two or more hyphens in a row become one.
  4. Remove a hyphen at the start or the end.

  Examples:
  - `Hongik Univ.` → `hongik-univ.json`
  - `Euljiro 3(sam)-ga` → `euljiro-3-ga.json`
  - `Children's Grand Park` → `children-s-grand-park.json`
  - `Seoul Nat'l Univ. of Education` → `seoul-nat-l-univ-of-education.json`

---

## Adding a subway line

Line files are in `data/lines/`.

```json
{
  "line": "Line 7",
  "circular": false,
  "source": "Korean names and coordinates: 서울시 역사마스터 정보 (Seoul Metropolitan Government, Seoul Open Data; license: 이용허락범위 제한 없음 = no limits on use), downloaded 2026-12-03. A transfer station uses the midpoint of its rows.",
  "stations": [
    { "name": "Nowon", "ko": "노원", "lat": 37.654836, "lng": 127.060462 },
    { "name": "Junggye", "ko": "중계", "lat": 37.644583, "lng": 127.064303 },
    { "name": "Hagye", "ko": "하계", "lat": 37.636352, "lng": 127.06799 }
  ]
}
```

- List stations **in order**. Stations next to each other are connected.
- Set `"circular": true` only if the line is a loop (like Line 2).
- A branch line (a line that splits off) should be a separate file.
- Add `ko`, `lat`, and `lng` for every station, taken from a public source. Write the source, its license, and the date in the file's `"source"` field.
- A transfer station must have the same `ko`, `lat`, and `lng` in every line file.
- Follow the [station name rules](#station-and-file-names). A transfer station is recognized when two lines use the same name.
- If you use public data, write the source in your PR and in the README's **Data sources** section.
- Run `mvn test` before you open a PR. `LineDataTest` checks that every station has a Korean name and coordinates in the Seoul area, and that a transfer station has the same values in every line file.

---

## Contributing code

- **Language**: Java 17 or later
- **Build tool**: Maven 3.9 or later (dependencies are listed in `pom.xml`)
- Put code in `src/main/java` and tests in `src/test/java`.
- Write **JUnit tests** for new features and bug fixes.
- Run all tests before opening a PR:

```bash
mvn test
```

- Use clear names for classes and methods (e.g. `MeetingPointFinder`, `distancesFrom`).
- Add short comments where the logic is not obvious.

---

## Using AI tools

AI tools are allowed in this project. If you used AI for your contribution, please write in your PR:

1. **What you asked the AI to do**
2. **How you checked the result** (tests, manual check, review)
3. **What you accepted, changed, or rejected**

You are responsible for every line you submit. Please make sure you understand your changes and can explain them during review.

---

## Questions?

Open an issue with the `question` label, or contact the maintainers:
[@lhhs00805](https://github.com/lhhs00805), [@yoomyeongju0113](https://github.com/yoomyeongju0113), [@jeonhajinn](https://github.com/jeonhajinn)

Thank you for helping groups find a fair place to meet! 🙌

