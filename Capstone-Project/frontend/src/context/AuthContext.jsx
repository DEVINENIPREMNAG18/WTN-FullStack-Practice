import React, { createContext, useContext, useState } from 'react';
import axiosClient from '../api/axiosClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('sms_user');
    return saved ? JSON.parse(saved) : null;
  });

  const login = async (email, password) => {
    const { data } = await axiosClient.post('/auth/login', { email, password });
    localStorage.setItem('sms_token', data.token);
    const profile = { email: data.email, fullName: data.fullName, role: data.role };
    localStorage.setItem('sms_user', JSON.stringify(profile));
    setUser(profile);
    return profile;
  };

  const register = async (payload) => {
    const { data } = await axiosClient.post('/auth/register', payload);
    localStorage.setItem('sms_token', data.token);
    const profile = { email: data.email, fullName: data.fullName, role: data.role };
    localStorage.setItem('sms_user', JSON.stringify(profile));
    setUser(profile);
    return profile;
  };

  const logout = () => {
    localStorage.removeItem('sms_token');
    localStorage.removeItem('sms_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
