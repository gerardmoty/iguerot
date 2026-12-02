/**
 * Serveur vocal d'Iguerot Hakodech — voix « Aurore » d'ElevenLabs.
 *
 * La clé ElevenLabs reste ICI, côté serveur, dans la variable d'environnement
 * ELEVENLABS_API_KEY (réglée dans Netlify, jamais dans le code ni dans l'APK).
 *
 *   POST /voix            { text, previous_text?, next_text? }  → audio/mpeg
 *   GET  /voix/verifier   → vérifie la clé, la voix Aurore et les crédits restants
 *
 * Chaque passage produit est conservé (Netlify Blobs) : un texte déjà lu une fois
 * ne coûte plus aucun crédit, quel que soit le nombre d'auditeurs.
 */
import { getStore } from "@netlify/blobs"
import type { Config, Context } from "@netlify/functions"

const MAX_CHARS = 2600
const API = "https://api.elevenlabs.io/v1"
const OUTPUT = "mp3_44100_96"

function num(name: string, def: number): number {
  const v = Number(Netlify.env.get(name))
  return Number.isFinite(v) && Netlify.env.get(name) !== undefined && Netlify.env.get(name) !== "" ? v : def
}

async function sha256(s: string): Promise<string> {
  const d = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(s))
  return [...new Uint8Array(d)].map((b) => b.toString(16).padStart(2, "0")).join("")
}

export default async (req: Request, context: Context) => {
  const url = new URL(req.url)

  // Jeton de l'application : bloque les appels qui ne viennent pas de l'APK.
  const appToken = Netlify.env.get("APP_TOKEN")
  if (appToken && req.headers.get("x-app-token") !== appToken) {
    return Response.json({ error: "acces_refuse" }, { status: 401 })
  }

  const apiKey = Netlify.env.get("ELEVENLABS_API_KEY")
  if (!apiKey) return Response.json({ error: "cle_manquante", message: "ELEVENLABS_API_KEY n'est pas réglée dans Netlify." }, { status: 500 })

  const voiceId = Netlify.env.get("VOICE_ID") || "ucMmKRQbfDEYyb2IIGax" // Aurore
  const model = Netlify.env.get("MODEL_ID") || "eleven_multilingual_v2"
  const settings = {
    stability: num("STABILITY", 0.5),          // 0–1 : plus haut = plus régulier
    similarity_boost: num("SIMILARITY", 0.75), // 0–1 : fidélité à la voix d'origine
    style: num("STYLE", 0.15),                 // 0+ : expressivité
    use_speaker_boost: true,
    speed: num("SPEED", 0.95),                 // 1 = normal ; < 1 = plus posé
  }

  // ---------------------------------------------------------------- Vérification
  if (req.method === "GET" && url.pathname.endsWith("/verifier")) {
    const h = { "xi-api-key": apiKey }
    const [voice, sub] = await Promise.all([
      fetch(`${API}/voices/${voiceId}`, { headers: h }),
      fetch(`${API}/user/subscription`, { headers: h }),
    ])
    const v = voice.ok ? await voice.json() : null
    const s = sub.ok ? await sub.json() : null
    return Response.json({
      cle_valide: sub.ok,
      voix_accessible: voice.ok,
      voix: v ? { id: voiceId, nom: v.name, categorie: v.category } : { id: voiceId, statut_http: voice.status },
      abonnement: s ? { formule: s.tier, caracteres_utilises: s.character_count, caracteres_max: s.character_limit } : null,
      modele: model,
      reglages: settings,
    })
  }

  if (req.method !== "POST") return Response.json({ error: "methode" }, { status: 405 })

  // ---------------------------------------------------------------- Synthèse
  let body: any
  try { body = await req.json() } catch { return Response.json({ error: "json_invalide" }, { status: 400 }) }
  const text = typeof body?.text === "string" ? body.text.trim() : ""
  const previous = typeof body?.previous_text === "string" ? body.previous_text.slice(-400) : undefined
  const next = typeof body?.next_text === "string" ? body.next_text.slice(0, 400) : undefined
  if (!text) return Response.json({ error: "texte_vide" }, { status: 400 })
  if (text.length > MAX_CHARS) return Response.json({ error: "texte_trop_long", max: MAX_CHARS }, { status: 413 })

  const key = await sha256(JSON.stringify({ voiceId, model, settings, OUTPUT, text, previous, next }))
  const store = getStore("voix-aurore")

  const cached = await store.get(key, { type: "stream" })
  if (cached) {
    return new Response(cached, { headers: { "content-type": "audio/mpeg", "x-cache": "hit" } })
  }

  const r = await fetch(`${API}/text-to-speech/${voiceId}?output_format=${OUTPUT}`, {
    method: "POST",
    headers: { "xi-api-key": apiKey, "content-type": "application/json", accept: "audio/mpeg" },
    body: JSON.stringify({ text, model_id: model, voice_settings: settings, previous_text: previous, next_text: next }),
  })
  if (!r.ok) {
    const detail = (await r.text()).slice(0, 600)
    return Response.json({ error: "elevenlabs", statut: r.status, detail }, { status: 502 })
  }
  const audio = await r.arrayBuffer()
  context.waitUntil(store.set(key, audio, { metadata: { chars: text.length, cree: Date.now() } }))
  return new Response(audio, { headers: { "content-type": "audio/mpeg", "x-cache": "miss" } })
}

export const config: Config = {
  path: ["/voix", "/voix/verifier"],
}
