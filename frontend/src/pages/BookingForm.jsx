import { useState, useContext, useEffect } from 'react';
import { AuthContext } from '../contexts/AuthContext';
import { useNavigate } from 'react-router-dom';
import './BookingForm.css';

function BookingForm({ spaceId }) {
  const { token } = useContext(AuthContext);
  const navigate = useNavigate();
  
  const [formData, setFormData] = useState({
    startTime: '',
    endTime: ''
  });
  const [error, setError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [announcements, setAnnouncements] = useState([]);
  const [loadingAnnouncements, setLoadingAnnouncements] = useState(false);

  // Загрузка объявлений
  useEffect(() => {
    const fetchAnnouncements = async () => {
      setLoadingAnnouncements(true);
      try {
        const response = await fetch('http://localhost:8080/announcement', {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });
        
        if (!response.ok) {
          throw new Error('Ошибка загрузки объявлений');
        }
        
        const data = await response.json();
        setAnnouncements(data);
      } catch (err) {
        console.error('Ошибка при загрузке объявлений:', err);
      } finally {
        setLoadingAnnouncements(false);
      }
    };

    fetchAnnouncements();
  }, [token]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setIsSubmitting(true);
  
    try {
      const requestData = {
        start: formData.startTime,
        end: formData.endTime
      };
  
      console.log("Отправляемые данные:", requestData);
  
      const response = await fetch('http://localhost:8080/booking', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(requestData)
      });
  
      if (!response.ok) {
        const errorData = await response.json().catch(() => null);
        throw new Error(
          errorData?.message || 
          `HTTP error! status: ${response.status}`
        );
      }
  
      const bookingId = await response.text();
      navigate(`/bookings/${bookingId}`);
    } catch (err) {
      console.error("Полная ошибка:", err);
      setError(
        err.message.includes('500') 
          ? 'Ошибка сервера. Попробуйте позже' 
          : err.message
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="booking-page-container">
      <div className="booking-form-container">
        <h3>Форма бронирования</h3>
        <h4>Время бронирования не более 1 часа</h4>
        {error && <div className="booking-error">{error}</div>}
        
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="startTime">Начало бронирования:</label>
            <input
              type="datetime-local"
              id="startTime"
              name="startTime"
              value={formData.startTime}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="endTime">Окончание бронирования:</label>
            <input
              type="datetime-local"
              id="endTime"
              name="endTime"
              value={formData.endTime}
              onChange={handleChange}
              min={formData.startTime}
              required
            />
          </div>
          <button 
            type="submit" 
            disabled={isSubmitting || !formData.startTime || !formData.endTime}
            className="submit-button"
          >
            {isSubmitting ? 'Отправка...' : 'Забронировать'}
          </button>
        </form>
      </div>

      <div className="announcements-wrapper">
        <div className="announcements-container">
          <h3>Объявления</h3>
          {loadingAnnouncements ? (
            <div className="loading">Загрузка объявлений...</div>
          ) : announcements.length > 0 ? (
            <ul className="announcements-list">
              {announcements.map(announcement => (
                <li key={announcement.id} className="announcement-item">
                  {announcement.message.slice(12, -2)}
                </li>
              ))}
            </ul>
          ) : (
            <div className="no-announcements">Нет текущих объявлений</div>
          )}
        </div>
      </div>
    </div>
  );
}

export default BookingForm;