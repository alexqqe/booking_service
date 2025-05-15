import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Header from "./components/Header";
import Profile from "./pages/Profile";
import Login from "./pages/Login";
import "./App.css";
import PrivateRoute from "./components/PrivateRoute";
import { AuthProvider } from "./contexts/AuthContext";

function App() {
  return (
      <AuthProvider>
        <Router>
          <Header />
          <main>
            <Routes>
              <Route path="/profile" element={<PrivateRoute> <Profile /> </PrivateRoute>} />
              <Route path="/login" element={<Login />} />
            </Routes>
          </main>
        </Router>
      </AuthProvider>
  );
}

export default App;
