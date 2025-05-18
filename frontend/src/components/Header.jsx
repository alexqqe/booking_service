import { useContext } from "react";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../contexts/AuthContext";
import "./Header.css";

export default function Header() {
  const { token, logout, user } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleProfileClick = () => {
    navigate(token ? "/profile" : "/login");
  };

  const handleLogoutClick = () => {
    logout();
    navigate("/login");
  };

  const handleBookingClick = () => {
    navigate("/booking");
  };

  const handleAdminClick = () => {
    navigate("/admin");
  };

  return (
    <header className="header">
      <h1 className="logo">Коворкинг</h1>
      <div className="header-buttons">
        {user?.role === "admin" && (
          <button className="admin-button" onClick={handleAdminClick}>
            Админ
          </button>
        )}
        {token && (
          <button className="booking-button" onClick={handleBookingClick}>
            Бронировать
          </button>
        )}
        <button className="profile-button" onClick={handleProfileClick}>
          Профиль
        </button>
        {token && (
          <button className="logout-button" onClick={handleLogoutClick}>
            Выйти
          </button>
        )}
      </div>
    </header>
  );
}