# Meetro 🚇

**Meet + Metro.** Meetro finds a fair subway station for your group, based on everyone's travel time and what you want to do there.

> 📌 **Course project.** Meetro was built as a team project for the Open Source Software course at Seoul National University of Science and Technology (Fall 2026). This is our final version for the course (v0.3.0): both the console demo and the Java Swing GUI work. Features we did not build in this term are marked as ⏭️ Next step below.

## Why Meetro?

When friends meet, someone usually has to travel much farther than everyone else. Even if you find the station that is halfway by distance, there is often nothing to do there. So the group goes back to the same familiar places, and the same person travels far every time.

Meetro solves this by looking at **two things at once**:

1. **Fairness**: how long each person needs to travel
2. **Purpose**: whether the station has something to do for your plan (food, café, movie, karaoke, study, or a walk)

## Who is it for?

University students and friend groups in Seoul who meet often but find it hard to choose a place that is fair for everyone.

## How it works

1. Each person enters their starting station.
2. The group chooses what they want to do today: **food, café, movie, karaoke, study, or walk**.
3. Meetro calculates how many stops each person needs to travel to every station, using **BFS (Breadth-First Search)** on the subway map.
4. Stations with no place for your purpose are removed.
5. The remaining stations are scored:

   ```
   total score = 100 × (0.7 × distance score + 0.3 × facility score)
   ```

   - **Distance score** (0 to 1): higher when the person who travels the longest still arrives quickly. You can also choose the smallest total travel time instead. It compares the stations in this search: the station with the least travel gets 1, and the station with the most travel gets 0.
   - **Facility score** (0 to 1): the station's score for your purpose (0 to 5), divided by 5.
   - Because the facility score also counts, the first station is not always the one with the shortest trip. For example, for Gangnam and Hongik Univ. with movie, Sindorim is first (score 90, the longest trip is 12 stops) and Sillim is second (score 88, the longest trip is 9 stops), because Sindorim has more cinemas.
6. Meetro shows the **top 3 stations**, how many stops and minutes each person needs to travel, and the facility score for your purpose.

## Example output

Three friends start from Gongneung, Hongik Univ., and Gangnam and want to go to a café:

```
===== Recommended stations for Cafe =====

1. Ttukseom  (score 100)
   Person 1 (Gongneung): 13 stops, about 26 min
   Person 2 (Hongik Univ.): 14 stops, about 28 min
   Person 3 (Gangnam): 12 stops, about 24 min
   Cafe score: 5 / 5
   Why this score: 219 cafés within 700m (more than most of our stations)

2. Seongsu  (score 90)
   Person 1 (Gongneung): 12 stops, about 24 min
   Person 2 (Hongik Univ.): 15 stops, about 30 min
   Person 3 (Gangnam): 11 stops, about 22 min
   Cafe score: 4 / 5
   Why this score: 189 cafés within 700m (more than many of our stations)

3. Konkuk Univ.  (score 86)
   Person 1 (Gongneung): 11 stops, about 22 min
   Person 2 (Hongik Univ.): 16 stops, about 32 min
   Person 3 (Gangnam): 10 stops, about 20 min
   Cafe score: 4 / 5
   Why this score: 196 cafés within 700m (more than many of our stations)

* Score compares the stations in this search (0-100).
* Travel time is an estimate (about 2 minutes per stop). Transfer time is not included.
```

This is a real result from the current data. With the "longest trip" mode, Ttukseom is first because nobody travels more than 14 stops. Seongsu was not in our old 12-station data, so it could not be recommended before.

## Features

| Priority | Feature | Status |
| --- | --- | --- |
| Core | Find the fairest station from each person's starting station (BFS) | ✅ Done |
| Core | Purpose-based recommendation (food, cafe, movie, karaoke, study, walk) | ✅ Done |
| Core | Console demo: enter stations and purpose, show top 3 | ✅ Done |
| Extension | Simple local UI (Java Swing) | ✅ Done |
| Extension | Search stations by Korean name (#38) | ✅ Done |
| Extension | Show why a station got its facility score, like "Why this score: 올림픽공원 +3, 잠실한강공원 +3" (#47, #54) | ✅ Done |
| Extension | Collect facility data automatically from public data (#20) | ✅ Done |
| Extension | Show GUI results as a table (#37) | ✅ Done |
| Extension | Typo suggestions for station names (#27) | ⏭️ Next step |
| Extension | Show station names in both English and Korean in the results (#51) | ⏭️ Next step |
| Extension | Search with an unfinished Korean character (#52) | ⏭️ Next step |
| Extension | Map search links | ⏭️ Next step |
| Extension | Personal travel conditions (e.g. "at most 1 transfer", "stations with elevators only") | ⏭️ Next step |
| Extension | Fairness history: give priority to people who traveled far last time | ⏭️ Next step |
| Extension | Update station data automatically when a station is renamed or closed | ⏭️ Next step |
| Extension | Park data for all of Seoul from the park shape data | ⏭️ Next step |
| Stretch | Return-home deadline and departure time for each person | ⏭️ Next step |
| Stretch | Total cost (transport fare + expected spending) | ⏭️ Next step |

⏭️ Next step: not in this term. The reason for each one is in #49 or in its own issue.

## Data

All data is stored as JSON files. You can report wrong data **without writing Java code** (see [CONTRIBUTING.md](CONTRIBUTING.md)).

```
data/
├── lines/         subway lines and stations
├── facilities/    facility scores around each station
└── sources/       public data for the facility tools, score rules, and our corrections
```

**Line file** (`data/lines/line7.json`, first 3 of 22 stations)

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

Stations listed next to each other are connected. If `circular` is `true` (as in `line2.json`), the last station is also connected to the first one. If two line files have a station with exactly the same name, Meetro connects them as one transfer station.

| Field | Used by Meetro? | What to write |
| --- | --- | --- |
| `line` | Yes (required) | The line name, e.g. `Line 7` |
| `circular` | Yes (required) | `true` only if the line is a loop, like Line 2 |
| `name` | Yes (required) | The official English station name |
| `ko` | Yes (optional) | The Korean station name used for Korean search, without the sub-name in parentheses, e.g. `교대` |
| `lat`, `lng` | Only by the facility tools (#20) | Latitude and longitude in decimal degrees |
| `source` | No (for people) | Where the Korean names and coordinates come from, their license, and the date |

**Facility file** (`data/facilities/gangnam.json`)

```json
{
  "station": "Gangnam",
  "updated": "2026-12",
  "source": "food, cafe, karaoke, study: stores within 700m from 소상공인시장진흥공단 상가(상권)정보 (public data API), scored with score-rules.json (2026-12-07) | movie, walk: cinemas, parks, forest trails, and Han River park entrances within 700m from the data in data/sources/, scored with score-rules.json (2026-12-07)",
  "facilities": { "food": 5, "cafe": 5, "movie": 5, "karaoke": 4, "study": 4, "walk": 1 },
  "counts": { "food": 1313, "cafe": 293, "karaoke": 36, "study": 8 },
  "places": [
    { "name": "CGV 강남", "type": "movie", "size": "big", "points": 3 },
    { "name": "메가박스 강남", "type": "movie", "size": "big", "points": 3 },
    { "name": "역삼문화공원", "type": "walk", "size": "small", "points": 1 }
  ]
}
```

| Field | Used by Meetro? | What to write |
| --- | --- | --- |
| `station` | Yes (required) | The same name as in the line files |
| `facilities` | Yes (required) | A score from **0** (none) to **5** (a lot) for each purpose: `food`, `cafe`, `movie`, `karaoke`, `study`, `walk`. A missing purpose counts as 0. |
| `updated` | No (for people) | The month the tools made the file, e.g. `2026-12`. The tools write it. |
| `source` | No (for people) | Where the data comes from, the score rules, and the date. The tools write it. |
| `counts` | Yes (optional): for "Why this score" | The number of places for purposes with too many places to list, like `{ "cafe": 144 }`. The result shows it as "144 cafés within 700m (about the middle of our stations)". These scores compare our stations with each other (#20), so the result also says how the station compares. |
| `places` | Yes (optional): for "Why this score" | The places that were counted, so people can see why a station got its score. Each place has `"name"` and `"type"` (the purpose). FacilityWriter also writes `"size"` and `"points"`: cinemas are `"big"` (a multiplex, 3 points) or `"small"` (1 point), and parks are `"big"` (a park of 200,000㎡ or more, or a Han River park), `"small"` (a park of 10,000㎡ to 200,000㎡), or `"trail"` (a forest trail). The points of all places add up to the score before the maximum of 5. The console and the GUI show them under the score, like "Why this score: 노고산공원 +3, 경의선숲길 +2, 1 small park +1 (6 points, max 5)". |

The tools write `counts` and `places` together with the scores, so please do not edit them by hand. See [CONTRIBUTING.md](CONTRIBUTING.md) for how the tools score each purpose and how to report wrong data.

## Getting started

### Requirements

- Java 17 or later
- Apache Maven

### Install and test

```bash
git clone https://github.com/lhhs00805/Meetro.git
cd Meetro
mvn test
```

### Run Meetro

Run this **from the project folder** (the folder that has `data/`), because Meetro reads the data files from there:

```bash
mvn -q compile exec:java
```

Then answer the questions:

| Question | What you can type |
| --- | --- |
| How many people? | a number from 2 to 6 |
| Starting station | A station name in English or Korean. Upper/lower case, spaces, and symbols are ignored (`hongik univ` works for "Hongik Univ."). The part in parentheses is optional (`euljiro 3-ga` works for "Euljiro 3(sam)-ga"). Korean names can be entered with or without the suffix `역` (e.g. `강남` or `강남역`). English and Korean inputs can be mixed. Type `list` to see all stations. |
| What do you want to do? | a number (1–6) or a name (`food`, `cafe`, `movie`, `karaoke`, `study`, `walk`) |
| How should we compare travel? | `1` or Enter: fair (default), `2`: total |

If you type something wrong, Meetro asks again.

### Run Meetro with GUI

Meetro also provides a simple graphical user interface (GUI) built with Java Swing.

Run the following command from the project folder:

```bash
mvn -q compile exec:java "-Dexec.mainClass=com.meetro.GuiMain"
```

Keep the quotes around `-Dexec.mainClass=...`. Without them, Windows PowerShell splits the option and shows `Unknown lifecycle phase ".mainClass=com.meetro.GuiMain"`. The quoted command works in PowerShell, CMD, and Bash.

The GUI requires a desktop environment that supports Java Swing. If you use WSL, make sure GUI applications are supported.

#### How to use the GUI

1. Enter the starting station of each person.
2. Use **Add person** or **Remove** to set the group size (2–6 people).
3. Select a purpose: Food, Cafe, Movie, Karaoke, Study, or Walk.
4. Select a travel mode: **Fair** (default) or **Total**.
5. Click **Find meeting stations** to see the recommendations.

The GUI displays a side-by-side comparison table with:

- Up to 3 recommended meeting stations, arranged in ranked columns
- Overall scores (0–100) and facility scores (0–5)
- A **Why this score?** row explaining facility scores when detailed data is available
- The number of stops and estimated travel time for each person (2–6 people)
- Error messages for empty or unknown station names
- Station name suggestions for partial matches
- Notes about the score and travel time estimates

Hover over a table cell or station header to see its full text. Long facility explanations are shortened in the table to keep the results readable. A dash (—) indicates that detailed score information is unavailable.

The GUI uses the same recommendation algorithm, station matching rules, and score explanations as the console version. Station names can be entered in English or Korean, with or without the Korean station suffix `역`. English and Korean inputs can be mixed. Partial station names in either language can produce matching suggestions.

#### GUI comparison table examples

The following screenshots show the comparison table with the movie and walk data for all 64 stations.

**Movie recommendations**

![Movie recommendation comparison table](docs/images/gui-movie-comparison.png)

**Walk recommendations**

![Walk recommendation comparison table](docs/images/gui-walk-comparison.png)

The original console version is still available with `mvn -q compile exec:java`.

### Travel modes

- **Fair (default):** make the longest trip as short as possible, so nobody has to travel much more than the others.
- **Total:** make everyone's travel added together as small as possible. One person may travel much more than the others.
- **Ties:** if two stations have the same score and the same travel in the chosen mode, the one with less travel in the other mode comes first. In Total mode, this puts the station where the longest trip is shorter first. If they are still the same, they are sorted by name.

## Current limitations

- Only **Line 2 and part of Line 7** (64 stations) are on the map.
- All **64 stations** have facility data. Food, cafe, karaoke, and study are counted from public store data, so places registered under other names or codes may be missed.
- Travel time is an estimate: about **2 minutes per stop**. Transfer time and waiting time are not included.
- The score (0–100) compares the stations **within one search**, so the top station usually gets 90–100.
- A **study** score of 0 means that no study café was found with our data and rules (public store data, and only names with "스터디카페"). It does not prove there is none: some study cafés use other names or are registered under other codes (#20).
- For **walk**, most parks are treated as a circle around one point from the park data. For some big parks, this point is at the edge of the park, not in the middle, so the circle can reach places the park does not. For example, the point of 현충근린공원 is at its south end, so Sadang gets it (+3) although the real park may be more than 700m away. See `data/sources/corrections.json`.
- Station names can be entered in English or Korean, but recommendation results and station suggestions are currently displayed in English.
- Korean input requires a compatible font and input method. In some WSL environments, users may need to press Tab or confirm the final character before moving to another input field (#60).
- In some Windows terminals, Korean text and some symbols in **console** messages can appear broken (for example, `Unknown station: "��"`, or `cafés` shown as `caf?s`). The search itself still works, and the **GUI shows them correctly**, so we recommend the GUI. This is tracked in #50.

## Contributing

We welcome contributions! The easiest way to start is to **tell us about wrong facility data for a station you know well**, like a closed cinema or a missing park.
Please read [CONTRIBUTING.md](CONTRIBUTING.md) and our [Code of Conduct](CODE_OF_CONDUCT.md) before you open a pull request.

## Use of AI tools

We use AI tools during development. For each feature, we record what we asked the AI to do, how we checked the result, and what we accepted, changed, or rejected. Every change is reviewed by a team member before it is merged.

## Data sources

- **Station names and line order:** the official English station names on the Seoul Metro subway map. Our naming rules are in #6.
- **Korean station names and coordinates:** 서울시 역사마스터 정보 from Seoul Open Data (data.seoul.go.kr), downloaded on 2026-12-03 (#32). Its license has no limits on use (이용허락범위 제한 없음). Konkuk Univ. has one row for Line 2 and one for Line 7, so we use the midpoint of the two rows.
- **Facility scores:** food, cafe, karaoke, and study are counted with 소상공인시장진흥공단 상가(상권)정보 from the Public Data Portal (data.go.kr, storeListInRadius API, 이용허락범위 제한 없음) within 700m of each station, on 2026-12-07 (#20). The score ranges are in `data/sources/score-rules.json`. Movie and walk come from the tools below. Each facility file records its sources in its `source` field.
- **Big parks (walk tool):** 전국도시공원정보표준데이터 from the Public Data Portal (data.go.kr, modified 2026-06-22) and 서울시 주요 공원현황 from Seoul Open Data (이용허락범위 제한 없음), downloaded on 2026-12-03 (#34). Forest trail points were picked on Google Maps.
- **Nowon-gu parks (walk tool):** 서울시 생활권계획 시설(공원) 공간정보 from Seoul Open Data (2018 data, 이용허락범위 제한 없음), downloaded on 2026-12-05 (#35). The standard data has only 4 parks in Nowon-gu, so we added the Nowon-gu parks of 10,000㎡ or more from this data. Parks built after 2018 are not in it.
- **Han River park entrances (walk tool):** 한강공원 접근시설(나들목) 현황 from Seoul Open Data (공공누리 Type 1), downloaded on 2026-12-03 (#34).
- **Cinemas (movie tool):** 서울시 영화상영관 인허가 정보 from Seoul Open Data (이용허락범위 제한 없음), downloaded on 2026-12-03 (#36). Each row in the data is one screen, so screens at the same point count as one cinema, and only open screens are counted. The open status may not always be up to date.
- Rows we fixed or left out are in `data/sources/corrections.json`, with the reason for each one.
- If you add data from another public source, please list it here.

## License

Meetro is released under the [MIT License](LICENSE).

We chose the MIT License because it is short, easy to understand, and widely used. It lets anyone use, change, and share Meetro freely, as long as they keep our copyright notice. Since our goal is to make it easy for other students to contribute and reuse our code and station data, a simple permissive license fits our project best.

Data taken from public sources follows the terms of its original source.

## Team: Hello Java ☕

| Name | GitHub | Role |
| --- | --- | --- |
| Yoo Myeongju | [@yoomyeongju0113](https://github.com/yoomyeongju0113) | Project Docs & CI Setup, Public Store Data API, Food/Cafe/Karaoke/Study Data Tools, Store Score Ranges (64-station report), Code Review |
| Lim Hyunseo | [@lhhs00805](https://github.com/lhhs00805) | Project Lead & Setup, JSON Data Loading, Console & Swing GUI Development, Korean Station Search, GUI Comparison Table, Integration Testing & Release Management |
| Jeon Hajin | [@jeonhajinn](https://github.com/jeonhajinn) | Subway Line Data (Korean Names & Coordinates), BFS & Recommendation Algorithm, Movie/Walk Data Tools, Score Explanations, Data Validation & Final Docs Review |
