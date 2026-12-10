import { useState } from "react";
import { getApi, uploadApi } from "./config/api";

const App = () => {
  const [tickets, setTickets] = useState([]);

  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const [attachment, setAttachment] = useState(null);
  const [file, setFile] = useState(null);

  const getTicket = async () => {
    try {
      setLoading(true);
      setError(null);

      const data = await getApi("/tickets");

      console.log("API response", data);

      setTickets(data.items);
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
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
      <h1 className="font-bold text-3xl">KodaMovie</h1>
      <button
        onClick={getTicket}
        className="p-2 bg-blue-500 text-white rounded-xl border"
      >
        Get Ticket
      </button>

      {loading && <p>Loading tickets...</p>}

      {tickets.length > 0 ? (
        <table className="w-200 my-6 border-collapse">
          <thead>
            <tr className="bg-gray-100">
              <th className="border p-2">ID</th>
              <th className="border p-2">Name</th>
              <th className="border p-2">Price</th>
              <th className="border p-2">Stock</th>
            </tr>
          </thead>

          <tbody>
            {tickets.map((ticket) => (
              <tr key={ticket.id}>
                <td className="border p-2">{ticket.id}</td>
                <td className="border p-2">{ticket.name}</td>
                <td className="border p-2">{ticket.price}</td>
                <td className="border p-2">{ticket.availableStock}</td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <p>No tickets available</p>
      )}

      <hr className="my-4" />

      <h2 className="font-bold mb-2">Upload Attachment</h2>

      <input
        type="file"
        accept=".jpg, .jpeg, .png, .docx"
        onChange={(e) => setFile(e.target.files[0])}
        className="px-6 py-3 border"
      />

      <button
        onClick={uploadFile}
        className="ml-2 px-6 py-3 bg-blue-500 text-white text-lg rounded-2xl"
      >
        Upload
      </button>

      {attachment && <pre>{JSON.stringify(attachment, null, 2)}</pre>}

      {error && <p className="text-red-500">{error}</p>}
    </main>
  );
};

export default App;
