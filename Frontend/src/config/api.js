const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

export async function getApi(endpoint) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`);

  if (!response.ok) throw new Error("Failed to fetch api");

  return await response.json();
}

export async function postApi(endpoint, body) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(body),
  });

  if (!response.ok) throw new Error("Failed to post api");

  return await response.json();
}

export async function uploadApi(endpoint, file) {
  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    method: "POST",
    body: formData,
  });

  if (!response.ok) throw new Error("Failed to upload file");

  return await response.json();
}
