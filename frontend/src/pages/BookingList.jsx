import { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../contexts/AuthContext';
import './BookingList.css';

function BookingList() {
  const { token } = useContext(AuthContext);
  const navigate = useNavigate();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchBookings = async () => {
      try {
        const response = await fetch('http://localhost:8080/booking', {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });

        if (!response.ok) throw new Error('Ошибка загрузки бронирований');
        
        const data = await response.json();
        setBookings(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchBookings();
  }, [token]);

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('ru-RU');
  };

  if (loading) return <div className="loading">Загрузка...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="booking-list-container">
      <h1>Мои бронирования</h1>
      <button 
        onClick={() => navigate('/booking')}
        className="new-booking-btn"
      >
        + Новое бронирование
      </button>

      {bookings.length === 0 ? (
        <p>У вас нет активных бронирований</p>
      ) : (
        <div className="bookings-grid">
          {bookings.map(booking => (
            <div 
              key={booking.id} 
              className="booking-card"
              onClick={() => navigate(`/bookings/${booking.id}`)}
            >
              <h3>Бронирование #{booking.id}</h3>
              <p>Место: {booking.workplace?.id || 'Не указано'}</p>
              <p>Дата: {formatDate(booking.start)}</p>
              <p>Время: {new Date(booking.start).toLocaleTimeString('ru-RU', {hour: '2-digit', minute:'2-digit'})} - {new Date(booking.end).toLocaleTimeString('ru-RU', {hour: '2-digit', minute:'2-digit'})}</p>
              <span className={`status ${booking.status?.toLowerCase() || 'confirmed'}`}>
                {booking.status || 'Подтверждено'}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default BookingList;