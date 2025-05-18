import { useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../contexts/AuthContext';
import "./Profile.css";

export default function Profile() {
  const navigate = useNavigate();
  const { user } = useContext(AuthContext); // Получаем данные пользователя из контекста

  return (
    <div className="profile-page">
      <div className="profile-header">
        <h2>Профиль</h2>
        {user && (
          <div className="user-info">
            <div className="avatar-placeholder">
              {user.username || 'U'}
            </div>
            <h3>id: { user.id }</h3>
          </div>
        )}
      </div>
      
      <div className="profile-actions">
        <button 
          onClick={() => navigate('/bookings')}
          className="profile-button"
        >
          Мои бронирования
        </button>
      </div>
    </div>
  );
}