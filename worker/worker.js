const PROJECT = "ur-biores-e6db4";
const JWKS_URL = "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";

function b64u(s) {
  s = s.replace(/-/g, "+").replace(/_/g, "/");
    while (s.length % 4) s += "=";
      return Uint8Array.from(atob(s), c => c.charCodeAt(0));
      }

      async function verify(token) {
        const p = token.split(".");
          if (p.length !== 3) return null;
            const dec = new TextDecoder();
              const h = JSON.parse(dec.decode(b64u(p[0])));
                const c = JSON.parse(dec.decode(b64u(p[1])));
                  const now = Math.floor(Date.now() / 1000);
                    if (h.alg !== "RS256") return null;
                      if (c.aud !== PROJECT || c.iss !== "https://securetoken.google.com/" + PROJECT) return null;
                        if (!c.sub || c.exp < now || c.iat > now + 300) return null;
                          const jwks = await (await fetch(JWKS_URL, { cf: { cacheTtl: 3600, cacheEverything: true } })).json();
                            const jwk = jwks.keys.find(k => k.kid === h.kid);
                              if (!jwk) return null;
                                const key = await crypto.subtle.importKey("jwk", jwk, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["verify"]);
                                  const ok = await crypto.subtle.verify("RSASSA-PKCS1-v1_5", key, b64u(p[2]), new TextEncoder().encode(p[0] + "." + p[1]));
                                    return ok ? c : null;
                                    }

                                    const out = (code, text) =>
                                      new Response(JSON.stringify({ code, text }), { status: code === 200 ? 200 : code, headers: { "Content-Type": "application/json" } });

                                      export default {
                                        async fetch(request, env) {
                                            if (request.method !== "POST") return out(405, "POST only");
                                                try {
                                                      const auth = request.headers.get("Authorization") || "";
                                                            const token = auth.startsWith("Bearer ") ? auth.slice(7) : "";
                                                                  const user = token ? await verify(token) : null;
                                                                        if (!user) return out(401, "Login required.");

                                                                              const d = await request.json();
    const isSearch = new URL(request.url).pathname === "/search";
    const isAdmin = user.email_verified === true && ["edisondayags@gmail.com"].includes(String(user.email || "").toLowerCase());
    const lim = isSearch ? 20 : 25;
    const day = new Date(Date.now() + 8 * 3600 * 1000).toISOString().slice(0, 10);
    const lkey = (isSearch ? "s:" : "c:") + user.sub + ":" + day;
    let used = 0;
    try { used = parseInt((await env.LIMITS.get(lkey)) || "0", 10); } catch (e) {}
    if (!isAdmin && used >= lim) return out(429, isSearch ? "You've used your 20 free searches today, luv. Come back tomorrow, it resets at 12 AM." : "You've used your 25 free messages today, luv. Come back tomorrow, it resets at 12 AM.");
    if (!isAdmin) try { await env.LIMITS.put(lkey, String(used + 1), { expirationTtl: 172800 }); } catch (e) {}

    if (new URL(request.url).pathname === "/search") {
      const q = String(d.q || "").trim().slice(0, 200);
      if (!q) return out(400, "Bad query.");
      const order = d.prefer === "serper" ? ["serper", "tavily"] : ["tavily", "serper"];
      for (const p of order) {
        try {
          let hits = [];
          if (p === "tavily" && env.TAVILY_API_KEY) {
            const r = await fetch("https://api.tavily.com/search", {
              method: "POST",
              headers: { "Content-Type": "application/json", "Authorization": "Bearer " + env.TAVILY_API_KEY },
              body: JSON.stringify({ query: q, max_results: 5, search_depth: "basic" })
            });
            const j = await r.json();
            hits = (j.results || []).filter(x => x.url).map(x => ({ title: x.title || "", url: x.url, snippet: x.content || "" }));
          } else if (p === "serper" && env.SERPER_API_KEY) {
            const r = await fetch("https://google.serper.dev/search", {
              method: "POST",
              headers: { "Content-Type": "application/json", "X-API-KEY": env.SERPER_API_KEY },
              body: JSON.stringify({ q: q, gl: "ph", hl: "en", num: 5 })
            });
            const j = await r.json();
            hits = (j.organic || []).filter(x => x.link).map(x => ({ title: x.title || "", url: x.link, snippet: x.snippet || "" }));
          }
          if (hits.length) return new Response(JSON.stringify({ code: 200, hits: hits }), { status: 200, headers: { "Content-Type": "application/json" } });
        } catch (e) {}
      }
      return new Response(JSON.stringify({ code: 200, hits: [] }), { status: 200, headers: { "Content-Type": "application/json" } });
    }

                                                                                    const model = String(d.model || "");
                                                                                          if (!/^gemini[a-z0-9.\-]*$/.test(model)) return out(400, "Bad model.");
                                                                                                const b = d.body;
                                                                                                      if (!b || !Array.isArray(b.contents) || b.contents.length === 0) return out(400, "Bad body.");

                                                                                                            const safe = { contents: b.contents };
                                                                                                                  if (b.systemInstruction) safe.systemInstruction = b.systemInstruction;
                                                                                                                        if (b.generationConfig) safe.generationConfig = b.generationConfig;
                                                                                                                              if (false && d.search === true) safe.tools = [{ google_search: {} }];
                                                                                                                                    const payload = JSON.stringify(safe);
                                                                                                                                          if (payload.length > 6000000) return out(400, "Too large.");

                                                                                                                                                const us = env.US.jurisdiction("us");
      const r = await us.get(us.idFromName("gemini")).fetch("https://do/", { method: "POST", headers: { "x-model": model }, body: payload });
                                                                                                                                                                                                                  return new Response(JSON.stringify({ code: r.status, text: await r.text() }), {
                                                                                                                                                                                                                          status: 200,
                                                                                                                                                                                                                                  headers: { "Content-Type": "application/json" }
                                                                                                                                                                                                                                        });
                                                                                                                                                                                                                                            } catch (e) {
                                                                                                                                                                                                                                                  return out(500, "Server error");
                                                                                                                                                                                                                                                      }
                                                                                                                                                                                                                                                        }
                                                                                                                                                                                                                                                        };

export class GeminiUS {
  constructor(state, env) { this.env = env; }
  async fetch(req) {
    const model = req.headers.get("x-model");
    return fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "x-goog-api-key": this.env.GEMINI_API_KEY },
      body: await req.text()
    });
  }
}
