import { useState, useContext } from "react";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../contexts/AuthContext";
import "./Login.css";

export default function Login() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isRegistering, setIsRegistering] = useState(false);
  const [message, setMessage] = useState({ type: "", text: "" });
  const [isLoading, setIsLoading] = useState(false);

  const navigate = useNavigate();
  const { login } = useContext(AuthContext);

  const toggleMode = () => {
    setMessage({ type: "", text: "" });
    setIsRegistering((prev) => !prev);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ type: "", text: "" });
    setIsLoading(true);
  
    const endpoint = isRegistering ? "register" : "login";
    const url = `http://localhost:8080/auth/${endpoint}`;
  
    try {
      const response = await fetch(url, {
        method: "POST",
        headers: { 
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ username, password }),
      });
  
      const responseText = await response.text();
      let responseData = {};
      
      try {
        responseData = responseText ? JSON.parse(responseText) : {};
      } catch (e) {
        console.warn("Ответ не в JSON формате:", responseText);
      }

      // Обработка HTTP ошибок
      if (!response.ok) {
        switch (response.status) {
          case 400:
            throw new Error(
              responseData.message || 
              "Некорректный запрос. Проверьте введенные данные."
            );
          case 401:
            throw new Error(
              responseData.message || 
              "Неверные учетные данные. Проверьте имя пользователя и пароль."
            );
          case 404:
            throw new Error(
              responseData.message || 
              "Некорректный запрос."
            );
          default:
            throw new Error(
              responseData.message || 
              `Произошла ошибка (${response.status}). Попробуйте снова.`
            );
        }
      }

      // Обработка успешного ответа
      if (isRegistering) {
        setIsRegistering(false);
        setMessage({ 
          type: "success", 
          text: responseData.message || "Регистрация успешна. Теперь войдите." 
        });
      } else {
        if (!responseData.token) {
          throw new Error("Токен не получен");
        }
        login(responseData.token);
        navigate("/profile", { replace: true });
      }
  
    } catch (err) {
      console.error("Ошибка авторизации:", err);
      setMessage({ 
        type: "error", 
        text: err.message || "Произошла ошибка при авторизации" 
      });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="login-container">
      <form className="login-form" onSubmit={handleSubmit}>
        <h2>{isRegistering ? "Регистрация" : "Вход"}</h2>

        {message.text && (
          <div className={`alert ${message.type}`}>
            {message.text}
          </div>
        )}

        <div className="form-group">
          <label htmlFor="username">Имя пользователя</label>
          <input
            id="username"
            type="text"
            required
            minLength={3}
            disabled={isLoading}
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            placeholder="Введите имя пользователя"
          />
        </div>

        <div className="form-group">
          <label htmlFor="password">Пароль</label>
          <input
            id="password"
            type="password"
            required
            minLength={6}
            disabled={isLoading}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Введите пароль"
          />
        </div>

        <button 
          type="submit" 
          disabled={isLoading || !username || !password}
          className={isLoading ? "loading" : ""}
        >
          {isLoading ? (
            <span className="spinner"></span>
          ) : isRegistering ? "Зарегистрироваться" : "Войти"}
        </button>

        <div className="switch-mode">
          {isRegistering ? "Уже есть аккаунт?" : "Нет аккаунта?"}{" "}
          <button 
            type="button" 
            onClick={toggleMode}
            disabled={isLoading}
          >
            {isRegistering ? "Войти" : "Регистрация"}
          </button>
        </div>
      </form>
    </div>
  );
}