import { useState } from "react";
import { getApi, uploadApi } from "./config/api";

const App = () => {
  const [ticket, setTicket] = useState(null);
  const [error, setError] = useState(null);

  const [attachment, setAttachment] = useState(null);
  const [file, setFile] = useState(null);

  const getTicket = async () => {
    try {
      setError(null);

      const data = await getApi("/tickets/1");

      setTicket(data);
    } catch (error) {
      setError(error.message);
    }
  };

  const uploadFile = async () => {
    if (!file) {
      setError("Please select a file first");
      return;
    }

    try {
      setError(null);

      const data = await uploadApi("/tickets/1/attachments", file);

      setAttachment(data);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <main className="p-4">
      <h1>KodaMovie</h1>
      <button onClick={getTicket}>Get Ticket</button>

      {ticket && <pre>{JSON.stringify(ticket, null, 2)}</pre>}

      <hr className="my-4" />

      <h2 className="font-bold mb-2">Upload Attachment</h2>

      <input
        type="file"
        accept=".jpg, .jpeg, .png, .docx"
        onChange={(e) => setFile(e.target.files[0])}
        className="p-4 border"
      />

      <button
        onClick={uploadFile}
        className="ml-2 px-3 bg-blue-500 text-white rounded"
      >
        Upload
      </button>

      {attachment && <pre>{JSON.stringify(attachment, null, 2)}</pre>}

      {error && <p className="text-red-500">{error}</p>}
    </main>
  );
};

export default App;
