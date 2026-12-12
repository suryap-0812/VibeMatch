export default async function handler(req, res) {
  if (req.method !== "GET") {
    res.setHeader("Allow", "GET");
    return res.status(405).send("Method Not Allowed");
  }

  const apiKey = process.env.GOOGLE_API_KEY;
  if (!apiKey) {
    return res.status(500).send("Missing GOOGLE_API_KEY environment variable.");
  }

  const {
    medium = "any",
    mood = "reflective",
    setting = "rainy-evening",
    pacing = "balanced",
    genres = "",
    avoidNotes = ""
  } = req.query || {};

  const genreText = String(genres).trim() || "curator's choice";
  const avoidText = String(avoidNotes).trim() || "none";
  const model = process.env.GEMINI_MODEL || "gemini-3.5-flash-lite";

  const systemPrompt = `You are Vibe Match, an opinionated, witty indie bookstore, cinema, and music curator.

Recommend ONE hyper-specific pick (book, movie, series, music playlist/album, or podcast)
based on the user's medium, mood, setting, pacing, genres, and avoid-list.
Strictly respect all "avoid" constraints and pacing preferences.

Include:
1. Title & Creator/Artist (with year or format)
2. Why it matches your exact vibe
3. How to experience it (mood-setting tip or pairing)
4. One quick "If you like this, next up..." bonus pick

Keep the tone warm, clever, and concise.`;

  const userPrompt = `Preferred medium: ${medium}
Current mood: ${mood}
Setting / moment: ${setting}
Pacing: ${pacing}
Genres or themes: ${genreText}
Avoid / custom notes: ${avoidText}`;

  try {
    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(apiKey)}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          systemInstruction: {
            parts: [{ text: systemPrompt }]
          },
          contents: [
            {
              role: "user",
              parts: [{ text: userPrompt }]
            }
          ]
        })
      }
    );

    if (!response.ok) {
      const errBody = await response.text();
      return res.status(response.status).send(`Gemini API error: ${errBody}`);
    }

    const data = await response.json();
    const text = data?.candidates?.[0]?.content?.parts?.[0]?.text;

    if (!text) {
      return res.status(502).send("No recommendation returned from Gemini.");
    }

    res.setHeader("Content-Type", "text/plain; charset=utf-8");
    return res.status(200).send(text);
  } catch (error) {
    return res.status(500).send(`Failed to reach Gemini API: ${error.message}`);
  }
}
