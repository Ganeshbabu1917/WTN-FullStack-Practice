
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8084",
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 15000,
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");

    const publicRequest = [
      "/auth/login",
      "/auth/register",
    ].includes(config.url);

    if (token && !publicRequest) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url;

    const publicRequest = [
      "/auth/login",
      "/auth/register",
    ].includes(url);

    if (
      status === 401 &&
      !publicRequest &&
      localStorage.getItem("token")
    ) {
      localStorage.removeItem("token");
      localStorage.removeItem("user");

      window.location.replace("/login");
    }

    return Promise.reject(error);
  }
);

export default api;
