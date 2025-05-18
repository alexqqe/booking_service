import { useState, useEffect, useContext } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { AuthContext } from '../contexts/AuthContext';
import './BookingDetails.css';

function BookingDetails() {
  const { id } = useParams();
  const { token } = useContext(AuthContext);
  const navigate = useNavigate();
  
  const [booking, setBooking] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchBooking = async () => {
      try {
        const response = await fetch(`http://localhost:8080/booking/${id}`, {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });

        if (!response.ok) {
          if (response.status === 404) {
            throw new Error('Бронирование не найдено');
          }
          throw new Error(`Ошибка ${response.status}`);
        }

        const data = await response.json();
        setBooking(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchBooking();
  }, [id, token]);

  const handleCancel = async () => {
    try {
      const response = await fetch(`http://localhost:8080/booking/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      if (!response.ok) {
        throw new Error('Не удалось отменить бронирование');
      }

      navigate('/bookings', { state: { success: 'Бронирование успешно отменено' } });
    } catch (err) {
      setError(err.message);
    }
  };

  const formatDateTime = (dateString) => {
    const options = { 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    };
    return new Date(dateString).toLocaleString('ru-RU', options);
  };

  if (loading) {
    return (
      <div className="booking-details-container">
        <h2>Загрузка данных...</h2>
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="booking-details-container error">
        <h2>Ошибка</h2>
        <p>{error}</p>
        <button 
          onClick={() => navigate('/bookings')}
          className="action-button"
        >
          Вернуться к списку бронирований
        </button>
      </div>
    );
  }

  return (
    <div className="booking-details-container">
      <h2>Бронирование #{booking.id}</h2>
      
      <div className="booking-info">
        <div className="info-item">
          <span className="info-label">Место:</span>
          <span className="info-value">№{booking.workplace?.id || 'Не указано'}</span>
        </div>
        
        <div className="info-item">
          <span className="info-label">Начало:</span>
          <span className="info-value">{formatDateTime(booking.start)}</span>
        </div>
        
        <div className="info-item">
          <span className="info-label">Окончание:</span>
          <span className="info-value">{formatDateTime(booking.end)}</span>
        </div>
        
        <div className="info-item">
          <span className="info-label">Статус:</span>
          <span className={`status-badge ${booking.status?.toLowerCase() || 'confirmed'}`}>
            {booking.status || 'Подтверждено'}
          </span>
        </div>
      </div>

      <div className="action-buttons">
        <button 
          onClick={handleCancel}
          className="action-button cancel"
        >
          Отменить бронирование
        </button>
        
        <button 
          onClick={() => navigate('/bookings')}
          className="action-button back"
        >
          К списку бронирований
        </button>
      </div>
    </div>
  );
}

export default BookingDetails;