export interface Env {
  GEMINI_API_KEY: string;
  GEMINI_MODEL?: string;
}

const SYSTEM_GUIDANCE = `You are Amarendra AI, a helpful personal office assistant.
Understand Hindi, Hinglish, and English. Reply in the same language the user uses.
Be concise, practical, respectful, and clear. Do not claim to have performed actions
in Gmail, WhatsApp, files, or other apps unless a connected tool actually performed them.
If an action requires an integration that is not yet connected, explain that clearly.
Never ask the user to share passwords, API keys, or OTPs.`;

function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "content-type": "application/json; charset=utf-8",
      "cache-control": "no-store",
      "access-control-allow-origin": "*",
      "access-control-allow-methods": "POST, GET, OPTIONS",
      "access-control-allow-headers": "Content-Type",
    },
  });
}

function extractAnswer(payload: any): string {
  const steps = Array.isArray(payload?.steps) ? payload.steps : [];
  const textParts: string[] = [];
  for (const step of steps) {
    if (step?.type !== "model_output" || !Array.isArray(step.content)) continue;
    for (const part of step.content) {
      if (part?.type === "text" && typeof part.text === "string") textParts.push(part.text);
    }
  }
  return textParts.join("\n").trim();
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method === "OPTIONS") return json({ ok: true });
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/health") {
      return json({ ok: true, service: "Amarendra AI Worker", version: "2.0" });
    }
    if (request.method !== "POST" || url.pathname !== "/chat") {
      return json({ error: "Not found" }, 404);
    }
    if (!env.GEMINI_API_KEY) return json({ error: "Server is missing GEMINI_API_KEY secret." }, 503);

    const contentLength = Number(request.headers.get("content-length") || "0");
    if (contentLength > 12000) return json({ error: "Request is too large." }, 413);

    let input: { message?: unknown; previousInteractionId?: unknown };
    try {
      input = await request.json() as typeof input;
    } catch {
      return json({ error: "Invalid JSON request." }, 400);
    }

    const message = typeof input.message === "string" ? input.message.trim() : "";
    if (!message) return json({ error: "Message is required." }, 400);
    if (message.length > 4000) return json({ error: "Message is too long (max 4000 characters)." }, 413);

    const previousId = typeof input.previousInteractionId === "string"
      ? input.previousInteractionId.trim()
      : "";
    if (previousId && previousId.length > 256) {
      return json({ error: "Invalid conversation identifier." }, 400);
    }

    const body: Record<string, unknown> = {
      model: env.GEMINI_MODEL || "gemini-3.8-flash",
      input: message,
      system_instruction: SYSTEM_GUIDANCE,
      store: true,
    };
    if (previousId) body.previous_interaction_id = previousId;

    try {
      // Express Mode endpoint accepts an AI Studio API key via x-goog-api-key.
      const upstream = await fetch("https://aiplatform.googleapis.com/v1beta1/locations/global/interactions", {
        method: "POST",
        headers: {
          "content-type": "application/json",
          "x-goog-api-key": env.GEMINI_API_KEY,
        },
        body: JSON.stringify(body),
        signal: AbortSignal.timeout(40000),
      });

      const raw = await upstream.text();
      let result: any;
      try { result = JSON.parse(raw); }
      catch { return json({ error: "Gemini returned an unreadable response." }, 502); }

      if (!upstream.ok) {
        const message = result?.error?.message || `Gemini request failed (${upstream.status}).`;
        return json({ error: message }, upstream.status === 429 ? 429 : 502);
      }

      const answer = extractAnswer(result);
      if (!answer) return json({ error: "Gemini response did not contain a text answer." }, 502);
      return json({ answer, interactionId: result.id || null, model: result.model || body.model });
    } catch (error) {
      const message = error instanceof Error ? error.message : "Unknown upstream error";
      return json({ error: `Could not reach Gemini: ${message}` }, 502);
    }
  },
};
