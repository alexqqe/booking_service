import { useState, useContext } from "react";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../contexts/AuthContext";
import "./Login.css";

export default function Login() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isRegistering, setIsRegistering] = useState(false);
  const [error, setError] = useState("");
  const navigate = useNavigate();
  const { login } = useContext(AuthContext);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    const url = isRegistering
      ? "http://localhost:8080/api/register"
      : "http://localhost:8080/api/login";

    try {
      const response = await fetch(url, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ username, password }),
      });

      if (!response.ok) {
        throw new Error(`Ошибка ${response.status}`);
      }

      const data = await response.json();

      if (!isRegistering) {
        login(data.token);
        navigate("/profile");
      } else {
        setIsRegistering(false);
      }
    } catch (err) {
      setError(`Ошибка: ${err.message}`);
    }
  };

  return (
    <div className="login-container">
      <form onSubmit={handleSubmit} className="login-form">
        <h2>{isRegistering ? "Регистрация" : "Вход в аккаунт"}</h2>

        {error && <div className="error-message">{error}</div>}

        <label>
          Имя пользователя:
          <input
            type="text"
            required
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            placeholder="Введите имя пользователя"
          />
        </label>

        <label>
          Пароль:
          <input
            type="password"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Введите пароль"
          />
        </label>

        <button type="submit">{isRegistering ? "Зарегистрироваться" : "Войти"}</button>

        <div className="toggle-link">
          {isRegistering ? (
            <p>
              Уже есть аккаунт?{" "}
              <button type="button" onClick={() => setIsRegistering(false)}>
                Войти
              </button>
            </p>
          ) : (
            <p>
              Нет аккаунта?{" "}
              <button type="button" onClick={() => setIsRegistering(true)}>
                Зарегистрироваться
              </button>
            </p>
          )}
        </div>
      </form>
    </div>
  );
}
