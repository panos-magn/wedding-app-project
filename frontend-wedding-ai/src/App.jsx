import { useState } from "react";
import axios from "axios";

function App() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [token, setToken] = useState(null);

  // ΝΕΟ: Εδώ θα αποθηκεύουμε τα Projects μόλις έρθουν από το Backend
  const [projects, setProjects] = useState([]);

  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const response = await axios.post(
        "http://localhost:8080/api/auth/login",
        {
          email: email,
          password: password,
        },
      );
      setToken(response.data.token);
    } catch (error) {
      alert("Λάθος κωδικοί ή το Backend δεν τρέχει!");
      console.error(error);
    }
  };

  // ΝΕΑ ΛΕΙΤΟΥΡΓΙΑ: Τραβάει τα Projects σου από τη βάση!
  const fetchProjects = async () => {
    try {
      const response = await axios.get("http://localhost:8080/api/projects", {
        headers: {
          // Εδώ είναι το "Λουκέτο" του Swagger!
          Authorization: `Bearer ${token}`,
        },
      });

      setProjects(response.data); // Αποθηκεύουμε τα δεδομένα στο React

      if (response.data.length === 0) {
        alert("Η λίστα ήρθε, αλλά δεν έχεις κανένα project ακόμα!");
      }
    } catch (error) {
      alert("Αποτυχία! Ο πορτιέρης του Backend δεν σε άφησε να περάσεις.");
      console.error(error);
    }
  };

  return (
    <div
      style={{
        padding: "50px",
        fontFamily: "sans-serif",
        maxWidth: "600px",
        margin: "0 auto",
      }}
    >
      <h1>Wedding Film AI 🎬</h1>

      {!token ? (
        <form
          onSubmit={handleLogin}
          style={{
            display: "flex",
            flexDirection: "column",
            gap: "15px",
            maxWidth: "400px",
          }}
        >
          <h2>Είσοδος</h2>
          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            style={{ padding: "10px" }}
          />
          <input
            type="password"
            placeholder="Κωδικός"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            style={{ padding: "10px" }}
          />
          <button
            type="submit"
            style={{
              padding: "10px",
              background: "#333",
              color: "white",
              cursor: "pointer",
            }}
          >
            Login
          </button>
        </form>
      ) : (
        <div
          style={{
            backgroundColor: "#e8f5e9",
            padding: "20px",
            borderRadius: "8px",
          }}
        >
          <h2 style={{ color: "#2e7d32" }}>Είσαι συνδεδεμένος! 🔒</h2>

          {/* Κουμπί για να φέρει τα projects */}
          <button
            onClick={fetchProjects}
            style={{
              padding: "10px 20px",
              background: "#1976d2",
              color: "white",
              border: "none",
              borderRadius: "4px",
              cursor: "pointer",
              fontSize: "16px",
            }}
          >
            📥 Φέρε τα Projects μου
          </button>

          {/* Αν υπάρχουν projects, εμφάνισέ τα σε λίστα */}
          {projects.length > 0 && (
            <ul style={{ marginTop: "20px", padding: 0 }}>
              {projects.map((project) => (
                <li
                  key={project.id}
                  style={{
                    background: "white",
                    padding: "15px",
                    margin: "10px 0",
                    borderRadius: "6px",
                    listStyle: "none",
                    boxShadow: "0 2px 4px rgba(0,0,0,0.1)",
                  }}
                >
                  <h3 style={{ margin: "0 0 10px 0" }}>
                    💍 {project.coupleNames}
                  </h3>
                  <p style={{ margin: 0, color: "#666" }}>
                    Ημερομηνία: {project.eventDate}
                  </p>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}

export default App;
