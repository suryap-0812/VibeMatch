# ✨ Vibe Match

**Vibe Match** is an AI-powered **Book, Film, Series, Music & Podcast Curator** built with **Spring Boot**, **Spring AI**, and **Google Gemini**.

Instead of scrolling through endless rows of thumbnails, you tell Vibe Match six things about your current moment—**medium**, **mood**, **setting**, **pacing**, **genres/vibes**, and **things to avoid**—and it returns **one hyper-specific recommendation** complete with why it fits, how to experience it, and one "next up" bonus pick.

---

## Snapshots

### Desktop (`1440px`)

![Vibe Match Desktop Snapshot](docs/snapshots/desktop-1440.png)

---

## How It Works

1. **Frontend (`src/main/resources/static/index.html`)**
   - Built with the Taste design system (`cool-grey-cobalt` palette, `Schibsted Grotesk` + `JetBrains Mono` typography, split hero with a live curator preview, `letters-assemble` scroll moment, and pulsing `data-diagram` system cards).
   - Collects your six filters and sends a `GET /vibe` request via `fetch` + `URLSearchParams`, rendering the response in a live output panel with one-click copy support.
2. **Backend (`src/main/java/com/demo/vibematch/VibeController.java`)**
   - Exposes `GET /vibe` using Spring AI's `ChatClient`.
   - Combines your filters into a structured prompt for Gemini (`gemini-3.5-flash-lite` configured in `application.properties`), enforcing all `avoidNotes` and pacing constraints.
3. **Stateless by Design**
   - No accounts, databases, or tracking—every query is independent.

---

## Project Structure

```text
coffee-barista/
├── api/
│   └── vibe.js                     # Vercel Serverless Function (Node.js)
├── docs/
│   └── snapshots/
│       ├── desktop-1440.png
│       └── mobile-390.png
├── src/
│   ├── main/
│   │   ├── java/com/demo/vibematch/
│   │   │   ├── VibeMatchApplication.java
│   │   │   └── VibeController.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           └── assets/
│   └── test/
│       └── java/com/demo/vibematch/
│           ├── VibeMatchApplicationTests.java
│           └── VibeControllerTest.java
├── .gitignore
├── pom.xml
├── vercel.json
└── README.md
```

---

## Prerequisites

- **Java 21**
- **Google Gemini API Key** (`GOOGLE_API_KEY` environment variable)

---

## Running the App

Set your Gemini API key and start the Spring Boot server using the Maven wrapper:

```powershell
$env:GOOGLE_API_KEY="your-gemini-api-key"
.\mvnw.cmd spring-boot:run
```

Then open [http://localhost:8080](http://localhost:8080) in your browser.

---

## Deploying to Vercel

This repository includes [vercel.json](vercel.json) and a zero-dependency Node.js serverless function at [api/vibe.js](api/vibe.js) so you can deploy directly to Vercel without a separate Java host:

1. Import the repository in **Vercel**.
2. Keep the default settings (`vercel.json` serves `src/main/resources/static` and rewrites `/vibe` to `/api/vibe`).
3. In **Project Settings → Environment Variables**, add:
   - **Name:** `GOOGLE_API_KEY`
   - **Value:** your Google Gemini API key
   - *(Optional)* **Name:** `GEMINI_MODEL` (defaults to `gemini-3.5-flash-lite`)
4. Deploy!

---

## API Reference

### `GET /vibe`

All query parameters are optional:

| Parameter | Default | Description |
|---|---|---|
| `medium` | `any` | Format (`book`, `movie`, `series`, `music playlist or album`, `podcast`, `any`) |
| `mood` | `reflective` | Current mood (e.g., `curious`, `nostalgic`, `restless`) |
| `setting` | `rainy-evening` | Setting or moment (e.g., `late-night-coding`, `commute`, `road-trip`) |
| `pacing` | `balanced` | Pacing preference (`slow-burn`, `balanced`, `fast-paced`) |
| `genres` | `""` | Comma-separated genres or vibes (e.g., `mystery, fantasy`) |
| `avoidNotes` | `""` | Themes or constraints to exclude (e.g., `no horror, under 2 hours`) |

Example request:

```http
GET /vibe?medium=book&mood=curious&setting=rainy-evening&pacing=slow-burn&genres=mystery,fantasy&avoidNotes=no+horror
```

---

## Running Tests

```powershell
.\mvnw.cmd test -Dtest=VibeControllerTest
```
