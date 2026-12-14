"use strict";

const byId = id => document.getElementById(id);
const form = document.querySelector("form");
const dialog = document.querySelector("dialog");
const keys = ["displayName", "contactInfo", "signature", "avatar"];
const avatars = [...form.querySelectorAll('[name="avatar"]')];
let saved;
let busy = false;

function readDraft() {
  return Object.fromEntries(keys.map(key => [key, form.elements[key].value]));
}

function dirty() {
  return saved && keys.some(key => form.elements[key].value !== saved[key]);
}

function setStatus(message) {
  const changed = dirty();
  byId("fields").disabled = busy || !saved;
  byId("reset").disabled = busy || !saved;
  byId("retry").hidden = busy || Boolean(saved);
  byId("save").hidden = !saved;
  byId("save").disabled = busy || !changed;
  byId("discard").hidden = busy || !changed;
  byId("status").textContent = message || (changed ? "Unsaved changes" : "Up to date");
}

function preview() {
  const draft = readDraft();
  byId("portrait-art").setAttribute("href", "#" + draft.avatar);
  byId("name-preview").textContent = draft.displayName.trim() || "Your name";
  byId("contact-preview").textContent = draft.contactInfo.trim();
  byId("contact-preview").hidden = !draft.contactInfo.trim();
  byId("signature-block").hidden = !draft.signature.trim();
  byId("signature-preview").textContent = draft.signature.trim();
  byId("counter").textContent = draft.signature.length + " / 160";
}

function showError(id, message = "") {
  const element = byId(id);
  element.textContent = message;
  element.hidden = !message;
}

function fieldError(key, message) {
  const controls = key === "avatar" ? avatars : [byId(key)];
  for (const control of controls) {
    if (message) control.setAttribute("aria-invalid", "true");
    else control.removeAttribute("aria-invalid");
  }
  showError(key + "-error", message);
}

function clearErrors() {
  showError("problem");
  keys.forEach(key => fieldError(key));
}

function showProfile() {
  clearErrors();
  for (const key of keys) form.elements[key].value = saved[key];
  preview();
}

async function request(method) {
  if (busy) return;
  clearErrors();
  const draft = readDraft();
  busy = true;
  setStatus({ GET: "Loading profile…", PUT: "Saving…", POST: "Restoring…" }[method]);
  const options = { method, cache: "no-store" };
  if (method === "PUT") {
    options.headers = { "Content-Type": "application/json" };
    options.body = JSON.stringify(draft);
  }

  const timeout = new AbortController();
  const timer = setTimeout(() => timeout.abort(), 12000);
  let status;
  let focus;
  try {
    const path = method === "POST" ? "/api/profile/reset" : "/api/profile";
    const response = await fetch(path, { ...options, signal: timeout.signal });
    const data = await response.json();
    if (response.status === 400 && data.errors) {
      for (const key of keys) {
        if (data.errors[key]) {
          fieldError(key, data.errors[key]);
          focus ??= key === "avatar" ? avatars[0] : byId(key);
        }
      }
      showError("problem", data.message || "Check your entries and try again.");
      return;
    }
    if (!response.ok || !keys.every(key => typeof data[key] === "string") ||
        !avatars.some(option => option.value === data.avatar)) {
      throw new Error("Unexpected profile response");
    }
    saved = data;
    showProfile();
    status = { GET: "Up to date", PUT: "Changes saved", POST: "Sample restored" }[method];
  } catch {
    const action = { GET: "load", PUT: "save", POST: "reset" }[method];
    showError("problem", "Could not " + action + " the profile. Check your connection and try again.");
    if (!saved) status = "Profile unavailable";
  } finally {
    clearTimeout(timer);
    busy = false;
    setStatus(status);
    focus?.focus();
  }
}

form.addEventListener("input", event => {
  if (keys.includes(event.target.name)) fieldError(event.target.name);
  showError("problem");
  preview();
  setStatus();
});

form.addEventListener("submit", event => {
  event.preventDefault();
  if (busy || !dirty()) return;
  if (!byId("displayName").value.trim()) {
    fieldError("displayName", "Enter a display name.");
    byId("displayName").focus();
    return;
  }
  request("PUT");
});

byId("discard").addEventListener("click", () => {
  showProfile();
  setStatus("Edits discarded");
  byId("displayName").focus();
});
byId("retry").addEventListener("click", () => request("GET"));
byId("reset").addEventListener("click", () => dialog.showModal());
byId("cancel").addEventListener("click", () => dialog.close());
byId("restore").addEventListener("click", () => {
  dialog.close();
  request("POST");
});

request("GET");
