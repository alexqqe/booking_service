import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Header from "./components/Header";
import Profile from "./pages/Profile";
import Login from "./pages/Login";
import BookingForm from "./pages/BookingForm";
import BookingDetails from "./pages/BookingDetails";
import BookingList from "./pages/BookingList";
import Home from "./pages/Home";
import Admin from "./pages/Admin";
import "./App.css";
import PrivateRoute from "./components/PrivateRoute";
import { AuthProvider } from "./contexts/AuthContext";
import { useState, useEffect, useContext } from 'react';

function App() {
  return (
      <AuthProvider>
        <Router>
          <Header />
          <main>
            <Routes>
              <Route path="/profile" element={<PrivateRoute><Profile /></PrivateRoute>} />
              <Route path="/login" element={<Login />} />
              <Route path="/booking" element={<PrivateRoute><BookingForm /></PrivateRoute>} />
              <Route path="/admin" element={<PrivateRoute><Admin /></PrivateRoute>} />
              <Route path="/bookings/:id" element={<BookingDetails />} />
              <Route path="/bookings" element={<BookingList />} />
              <Route path="/" element={<Home />} />
            </Routes>
          </main>
        </Router>
      </AuthProvider>
  );
}

export default App;
