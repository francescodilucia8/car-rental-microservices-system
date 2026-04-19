import React from "react";
import ReactDOM from "react-dom/client";
import App from "./App";
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import { UserProvider } from "./context/UserContext";
import { CookiesProvider } from 'react-cookie'; // 👈 Aggiunto

ReactDOM.createRoot(document.getElementById("root")!).render(
    <React.StrictMode>
        <CookiesProvider>
            <UserProvider>
                <App />
            </UserProvider>
        </CookiesProvider>
    </React.StrictMode>
);
