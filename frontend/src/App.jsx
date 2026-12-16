
import { useState } from "react";
import "./App.css";

const API_URL = `${import.meta.env.VITE_API_URL}/api/users`;
const AI_API_URL = `${import.meta.env.VITE_API_URL}/api/recommendations`;
function App() {
  const [name, setName] = useState("");
  const [hobbyInput, setHobbyInput] = useState("");
  const [hobbies, setHobbies] = useState([]);
  const [message, setMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const [recommendations, setRecommendations] = useState([]);
  const [isGenerating, setIsGenerating] = useState(false);
  const [aiError, setAiError] = useState("");

  function addHobby() {
    const hobby = hobbyInput.trim();

    if (!hobby) return;

    setHobbies([...hobbies, hobby]);
    setHobbyInput("");
    setRecommendations([]);
    setAiError("");
  }

  function removeHobby(index) {
    setHobbies(hobbies.filter((_, i) => i !== index));
    setRecommendations([]);
    setAiError("");
  }

  function moveHobby(index, direction) {
    const newHobbies = [...hobbies];
    const newIndex = index + direction;

    if (newIndex < 0 || newIndex >= hobbies.length) return;

    [newHobbies[index], newHobbies[newIndex]] =
      [newHobbies[newIndex], newHobbies[index]];

    setHobbies(newHobbies);
    setRecommendations([]);
    setAiError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!name.trim() || hobbies.length === 0) {
      setMessage("Enter your name and at least one hobby.");
      return;
    }

    setIsSubmitting(true);
    setMessage("");

    try {
      const response = await fetch(API_URL, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          name: name.trim(),
          hobbies,
        }),
      });

      if (!response.ok) {
        throw new Error("Unable to save your details. Please try again.");
      }

      setMessage("Your details have been saved successfully!");
    } catch (error) {
      setMessage(error.message);
    } finally {
      setIsSubmitting(false);
    }
  }

  async function getRecommendations() {
    if (hobbies.length === 0) {
      setAiError("Please add at least one hobby first.");
      return;
    }

    setIsGenerating(true);
    setRecommendations([]);
    setAiError("");

    try {
      const response = await fetch(AI_API_URL, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ hobbies }),
      });

      if (!response.ok) {
        const errorBody = await response.text();
        throw new Error(
          errorBody || `AI request failed (${response.status}).`
        );
      }

      const data = await response.json();

      if (!data.recommendations || data.recommendations.length !== 3) {
        throw new Error("The AI did not return three recommendations.");
      }

      setRecommendations(data.recommendations);
    } catch (error) {
      setAiError(
        error.message ||
          "Something went wrong while generating recommendations."
      );
    } finally {
      setIsGenerating(false);
    }
  }

  return (
    <main className="app">
      <header className="header">
        <h1>Hobby<span>AI</span></h1>
        <p>Discover hobbies that match your interests.</p>
      </header>

      <section className="card">
        <h2>Let's get to know you</h2>
        <p className="description">
          Add your hobbies in order of priority.
        </p>

        <form onSubmit={handleSubmit}>
          <label htmlFor="name">Your name</label>
          <input
            id="name"
            value={name}
            onChange={(event) => setName(event.target.value)}
            placeholder="Enter your name"
            required
          />

          <label htmlFor="hobby">Add your hobbies</label>

          <div className="hobby-input">
            <input
              id="hobby"
              value={hobbyInput}
              onChange={(event) => setHobbyInput(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === "Enter") {
                  event.preventDefault();
                  addHobby();
                }
              }}
              placeholder="e.g. Photography, Coding, Music"
            />
            <button type="button" onClick={addHobby}>
              Add
            </button>
          </div>

          <div className="hobby-list">
            {hobbies.map((hobby, index) => (
              <div className="hobby-item" key={index}>
                <span className="priority">{index + 1}</span>
                <span className="hobby-name">{hobby}</span>

                <div className="hobby-actions">
                  <button
                    type="button"
                    disabled={index === 0}
                    onClick={() => moveHobby(index, -1)}
                    aria-label={`Move ${hobby} up`}
                  >
                    ↑
                  </button>

                  <button
                    type="button"
                    disabled={index === hobbies.length - 1}
                    onClick={() => moveHobby(index, 1)}
                    aria-label={`Move ${hobby} down`}
                  >
                    ↓
                  </button>

                  <button
                    type="button"
                    onClick={() => removeHobby(index)}
                    aria-label={`Remove ${hobby}`}
                  >
                    ×
                  </button>
                </div>
              </div>
            ))}
          </div>

          <button
            className="submit-button"
            type="submit"
            disabled={isSubmitting}
          >
            {isSubmitting ? "Saving..." : "Save My Details"}
          </button>

          {message && <p className="status-message">{message}</p>}
        </form>
      </section>

      <section className="ai-section">
        <h2>Discover Your Next Hobby ✨</h2>
        <p className="description">
          Let AI analyze your interests and suggest three new hobbies.
        </p>

        <button
          className="ai-button"
          type="button"
          onClick={getRecommendations}
          disabled={isGenerating || hobbies.length === 0}
        >
          {isGenerating
            ? "Finding hobbies for you..."
            : "Get AI Recommendations"}
        </button>

        {isGenerating && (
          <p className="ai-loading">
            Gemini is analyzing your interests. Please wait...
          </p>
        )}

        {aiError && <p className="ai-error">{aiError}</p>}

        {recommendations.length > 0 && (
          <div className="recommendations">
            <h3>Your Top 3 Recommended Hobbies</h3>

            <div className="recommendation-list">
              {recommendations.map((item, index) => (
                <article className="recommendation-card" key={index}>
                  <span className="recommendation-number">
                    Recommendation {index + 1}
                  </span>

                  <h3>{item.name}</h3>

                  <h4>Why this suits you</h4>
                  <p>{item.reason}</p>

                  <h4>How to get started</h4>
                  <p>{item.gettingStarted}</p>
                </article>
              ))}
            </div>
          </div>
        )}
      </section>

      <footer>Made with HobbyAI</footer>
    </main>
  );
}

export default App;
