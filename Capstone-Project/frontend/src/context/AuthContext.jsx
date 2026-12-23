import React, { createContext, useContext, useState } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('lms_user');
    return saved ? JSON.parse(saved) : null;
  });

  const saveSession = (data) => {
    localStorage.setItem('lms_token', data.token);
    const userObj = {
      userId: data.userId,
      fullName: data.fullName,
      email: data.email,
      role: data.role
    };
    localStorage.setItem('lms_user', JSON.stringify(userObj));
    setUser(userObj);
  };

  const login = async (email, password) => {
    const { data } = await api.post('/api/auth/login', { email, password });
    saveSession(data);
    return data;
  };

  const register = async (fullName, email, password, role, department = 'Computer Science') => {
    const { data } = await api.post('/api/auth/register', { fullName, email, password, role });
    saveSession(data);
    try {
      await api.post('/api/users', {
        authUserId: data.userId,
        fullName,
        email,
        role,
        department,
        bio: `${role} on LMS Portal`
      });
    } catch (_) {
      // Profile sync is best-effort if already exists
    }
    return data;
  };

  const logout = () => {
    localStorage.removeItem('lms_token');
    localStorage.removeItem('lms_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
