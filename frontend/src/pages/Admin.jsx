import { useState, useEffect, useContext } from 'react';
import { AuthContext } from '../contexts/AuthContext';
import { useNavigate } from 'react-router-dom';
import './Admin.css';

function Admin() {
  const { user, token } = useContext(AuthContext);
  const navigate = useNavigate();
  
  const [users, setUsers] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [places, setPlaces] = useState([]);
  const [announcements, setAnnouncements] = useState([]);
  const [newPlace, setNewPlace] = useState({ 
    name: '', 
    description: '', 
    capacity: 0 
  });
  const [newAnnouncement, setNewAnnouncement] = useState({
    message: ''
  });
  const [selectedUserId, setSelectedUserId] = useState('');
  const [selectedAnnouncementId, setSelectedAnnouncementId] = useState('');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  // Загрузка данных
  useEffect(() => {
    if (user?.role === 'admin') {
      fetchAllData();
    } else {
      navigate('/');
    }
  }, [user]);

  const fetchAllData = async () => {
    setIsLoading(true);
    try {
      await Promise.all([fetchBookings(), fetchPlaces(), fetchAnnouncements()]);
    } catch (err) {
      setError('Ошибка загрузки данных');
    } finally {
      setIsLoading(false);
    }
  };

  const fetchAnnouncements = async () => {
    const response = await fetch('http://localhost:8080/announcement', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    if (!response.ok) {
      throw new Error('Ошибка загрузки объявлений');
    }
    
    const data = await response.json();
    setAnnouncements(data);
  };

  const fetchBookings = async () => {
    const response = await fetch('http://localhost:8080/booking', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    if (!response.ok) {
      throw new Error('Ошибка загрузки бронирований');
    }
    
    const data = await response.json();
    setBookings(data);
  };

  const fetchPlaces = async () => {
    const response = await fetch('http://localhost:8080/places', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    if (!response.ok) {
      throw new Error('Ошибка загрузки мест');
    }
    
    const data = await response.json();
    setPlaces(data);
  };

  // Создание объявления
  const createAnnouncement = async () => {
    if (!newAnnouncement.message.trim()) return;
    
    setIsLoading(true);
    setError('');
    
    try {
      const response = await fetch('http://localhost:8080/announcement', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ message: newAnnouncement.message })
      });
      
      if (!response.ok) {
        const errorData = await response.json().catch(() => null);
        throw new Error(errorData?.message || 'Ошибка создания объявления');
      }
      
      setNewAnnouncement({ message: '' });
      await fetchAnnouncements();
      alert('Объявление успешно создано');
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  // Удаление объявления
  const deleteAnnouncement = async () => {
    if (!selectedAnnouncementId) return;
    
    if (!window.confirm('Вы уверены, что хотите удалить это объявление?')) return;
    
    setIsLoading(true);
    setError('');
    
    try {
      const response = await fetch(`http://localhost:8080/announcement/${selectedAnnouncementId}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      if (!response.ok) {
        throw new Error('Ошибка удаления объявления');
      }
      
      setSelectedAnnouncementId('');
      await fetchAnnouncements();
      alert('Объявление успешно удалено');
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <div className="admin-container">Загрузка...</div>;
  }

  // Назначение админом
  const makeAdmin = async () => {
    if (!selectedUserId) return;
    
    setIsLoading(true);
    setError('');
    
    try {
      const response = await fetch(`http://localhost:8080/auth/admin/${selectedUserId}`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
        }
      });
      
      if (!response.ok) {
        const errorData = await response.json().catch(() => null);
        throw new Error(errorData?.message || 'Ошибка назначения админа');
      }
      
      alert('Пользователь успешно назначен администратором');
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  // Удаление бронирования
  const deleteBooking = async (bookingId) => {
    if (!window.confirm('Вы уверены, что хотите удалить бронирование?')) return;
    
    setIsLoading(true);
    setError('');
    
    try {
      const response = await fetch(`http://localhost:8080/booking/${bookingId}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      if (!response.ok) {
        throw new Error('Ошибка удаления бронирования');
      }
      
      await fetchBookings();
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  // Добавление места
  const addPlace = async () => {
    setIsLoading(true);
    setError('');
    
    try {
      const response = await fetch('http://localhost:8080/places', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(newPlace)
      });
      
      if (!response.ok) {
        const errorData = await response.json().catch(() => null);
        throw new Error(errorData?.message || 'Ошибка добавления места');
      }
      
      setNewPlace({ name: '', description: '', capacity: 0 });
      await fetchPlaces();
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  // Удаление места
  const deletePlace = async (placeId) => {
    if (!window.confirm('Вы уверены, что хотите удалить это место?')) return;
    
    setIsLoading(true);
    setError('');
    
    try {
      const response = await fetch(`http://localhost:8080/places/${placeId}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      if (!response.ok) {
        throw new Error('Ошибка удаления места');
      }
      
      await fetchPlaces();
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <div className="admin-container">Загрузка...</div>;
  }

  return (
    <div className="admin-container">
      <h1>Панель администратора</h1>
      {error && <div className="error-message">{error}</div>}

      <section className="admin-section">
        <h2>Пользователи</h2>
        <div className="user-controls">
            <input 
                type="text"
                placeholder="Введите ID пользователя"
                value={selectedUserId}
                onChange={(e) => setSelectedUserId(e.target.value)}
                disabled={isLoading}
            />
            <button 
                onClick={makeAdmin}
                disabled={!selectedUserId || isLoading}
            >
                Назначить администратором
            </button>
        </div>

      </section>

      <section className="admin-section">
        <h2>Бронирования</h2>
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Пользователь</th>
                <th>Место</th>
                <th>Дата</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {bookings.map(booking => (
                <tr key={booking.id}>
                  <td>{booking.id}</td>
                  <td>{booking.userId}</td>
                  <td>{booking.workplace.id}</td>
                  <td>{new Date(booking.start).toLocaleString()}</td>
                  <td>
                    <button 
                      onClick={() => deleteBooking(booking.id)}
                      disabled={isLoading}
                      className="danger"
                    >
                      Удалить
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

    <section className="admin-section">
    <h2>Места</h2>

    <div className="form-group">
        <h3>Добавить новое место</h3>
        <button 
        onClick={addPlace}
        >
        Добавить место
        </button>
    </div>

    <div className="table-container">
        <table>
        <thead>
            <tr>
            <th>ID</th>
            <th>Действия</th>
            </tr>
        </thead>
        <tbody>
            {places.map(place => (
            <tr key={place.id}>
                <td>{place.id}</td>
                <td>
                <button 
                    onClick={() => deletePlace(place.id)}
                    disabled={isLoading}
                    className="danger"
                >
                    Удалить
                </button>
                </td>
            </tr>
            ))}
        </tbody>
        </table>
    </div>
    </section>

        <section className="admin-section">
        <h2>Управление объявлениями</h2>

        <div className="form-group">
        <h3>Создать новое объявление</h3>
        <input
            type="text"
            placeholder="Текст объявления"
            value={newAnnouncement.message}
            onChange={(e) => setNewAnnouncement({ message: e.target.value })}
            disabled={isLoading}
        />
        <button 
            onClick={createAnnouncement}
            disabled={!newAnnouncement.message.trim() || isLoading}
        >
            Создать объявление
        </button>
        </div>

        <div className="announcements-list-container">
        <h3>Активные объявления</h3>
        {announcements.length > 0 ? (
            <ul className="announcements-list">
            {announcements.map(announcement => (
                <li key={announcement.id} className="announcement-item">
                <div className="announcement-content">
                    {announcement.message.slice(12, -2)}
                </div>
                <button
                    onClick={() => {
                    setSelectedAnnouncementId(announcement.id);
                    deleteAnnouncement();
                    }}
                    disabled={isLoading}
                    className="danger small-btn"
                >
                    Удалить
                </button>
                </li>
            ))}
            </ul>
        ) : (
            <p className="no-announcements">Нет активных объявлений</p>
        )}
        </div>
        </section>
    </div>
  );
}

export default Admin;