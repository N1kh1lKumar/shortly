
const form = document.querySelector("#shorten-form");
const input = document.querySelector("#long-url");
const customCodeInput = document.querySelector("#custom-code");
const expiresAtInput = document.querySelector("#expires-at");
const result = document.querySelector("#result");
const message = document.querySelector("#message");
const analytics = document.querySelector("#analytics");
const button = form.querySelector("button");

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  result.hidden = true;
  analytics.hidden = true;
  message.textContent = "";

  let parsed;
  try {
    parsed = new URL(input.value.trim());
  } catch {
    message.textContent = "Enter a valid URL.";
    return;
  }

  if (!["http:", "https:"].includes(parsed.protocol)) {
    message.textContent = "Only HTTP and HTTPS URLs are supported.";
    return;
  }

  button.disabled = true;
  button.textContent = "Connecting…";
  try {
    const response = await fetch("/api/v1/url/shorten",  {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        longUrl: parsed.href,
        customCode: customCodeInput.value.trim() || null,
        expiresAt: expiresAtInput.value ? new Date(expiresAtInput.value).toISOString() : null
      })
    });

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      throw new Error(data.message || "Unable to shorten this URL. Please try again.");
    }

    const shortUrl = data.shortUrl;
    if (!shortUrl) throw new Error("The API response did not include a shortUrl.");

    result.replaceChildren();
    const title = document.createElement("strong");
    title.textContent = "Your shortened URL";
    const link = document.createElement("a");
    link.href = shortUrl;
    link.textContent = shortUrl;
    link.target = "_blank";
    link.rel = "noopener noreferrer";
    result.append(title, link);
    const code = new URL(shortUrl).pathname.replace(/^\/+|\/+$/g, "");
    if (code) {
      const qr = document.createElement("img");
      qr.className = "qr-code";
      qr.src = data.qrCodeUrl
        ? new URL(data.qrCodeUrl).pathname
        : `/api/v1/url/qr/${encodeURIComponent(code)}`;
      qr.alt = "QR code for shortened URL";
      result.append(qr);
    }
    result.hidden = false;

    if (code) {
      const analyticsResponse = await fetch(`/api/v1/url/${encodeURIComponent(code)}/analytics`);
      if (analyticsResponse.ok) {
        const stats = await analyticsResponse.json();
        analytics.replaceChildren();
        const title = document.createElement("strong");
        title.textContent = "Link analytics";
        const clicks = document.createElement("span");
        clicks.textContent = `Clicks: ${stats.clickCount ?? 0}`;
        analytics.append(title, clicks);
        analytics.hidden = false;
      }
    }
  } catch (error) {
    message.textContent = error.message || "Could not connect to the backend. The API may not be implemented yet.";
  } finally {
    button.disabled = false;
    button.innerHTML = 'Shorten URL <span aria-hidden="true">→</span>';
  }
});
