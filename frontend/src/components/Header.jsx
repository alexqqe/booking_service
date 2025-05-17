import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { logout } from "../contexts/AuthContext";
import "./Header.css";

export default function Header() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem("token");
    setIsAuthenticated(!!token);
  }, []);

  const handleProfileClick = () => {
    navigate(isAuthenticated ? "/profile" : "/login");
  };

  const handleLogoutClick = () => {
      logout();
      navigate("/login");
    };

  return (
    <header className="header">
      <h1 className="logo">Коворкинг</h1>
      <div className="header-buttons">
          <button className="profile-button" onClick={handleProfileClick}>
            Профиль
          </button>
          {isAuthenticated && (
            <button className="logout-button" onClick={handleLogoutClick}>
              Выйти
            </button>
          )}
        </div>
    </header>
  );
}
