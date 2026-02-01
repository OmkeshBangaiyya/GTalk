import React, { createContext, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { socket } from "../api/socket";

export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const storedToken = localStorage.getItem("gtalk_token");
    const storedUser = localStorage.getItem("gtalk_user");

    if (storedToken && storedUser) {
      setToken(storedToken);
      setUser(JSON.parse(storedUser));
      // Connect WebSocket when restoring session
      socket.connect(storedToken);
    }

    setLoading(false);
  }, []);

  const login = (userData, jwtToken) => {
    localStorage.setItem("gtalk_token", jwtToken);
    localStorage.setItem("gtalk_user", JSON.stringify(userData));
    setUser(userData);
    setToken(jwtToken);
    // Connect WebSocket on login
    socket.connect(jwtToken);
  };

  const logout = () => {
    localStorage.removeItem("gtalk_token");
    localStorage.removeItem("gtalk_user");
    setUser(null);
    setToken(null);
    // Disconnect WebSocket on logout
    socket.disconnect();
    // Redirect to login page
    navigate("/login");
    // Force page reload to ensure clean state
    window.location.reload();
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: !!token,
        login,
        logout,
        loading,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
