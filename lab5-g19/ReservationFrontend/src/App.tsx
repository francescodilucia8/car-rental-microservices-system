import {BrowserRouter, Routes, Route } from "react-router-dom"
import HomePage from "./pages/HomePage.tsx";
import ModelsPage from "./pages/ModelsPage.tsx";
import Header from "./components/Header.tsx";
import VehiclesPage from "./pages/VehiclesPages.tsx";
import ModelFormPage from "./pages/ModelFormPage.tsx";
import VehicleFormPage from "./pages/VehicleFormPage.tsx";
import VehicleMaintenancesPage from "./pages/VehicleMaintenancesPage.tsx";
import VehicleMaintenanceDetailPage from "./pages/VheicleMaintenanceDetailPage.tsx";
import VehicleNotesPage from "./pages/VehicleNotesPage.tsx";
import VehicleNoteForm from "./components/VehicleNoteForm.tsx";
import SearchAvailability from "./pages/SearchAvailability.tsx";
import ReservationList from "./pages/ReservationList.tsx";
import SuccessPaymentPage from "./pages/SuccessPaymentPage.tsx";
import CancelPaymentPage from "./pages/CancelPaymentPage.tsx";
import DropoffPaymentPage from "./pages/DropoffPaymentPage.tsx";

export default function App(){
    return (
        <BrowserRouter basename="/ui">
            <Header />
            <Routes>
                <Route path='/' element={<HomePage />} />
                <Route path='/models' element={<ModelsPage />} />
                <Route path='/models/new' element={<ModelFormPage />} />
                <Route path='/models/edit/:id' element={<ModelFormPage />} />
                <Route path='/vehicles' element={<VehiclesPage />} />
                <Route path='/vehicles/new' element={<VehicleFormPage />} />
                <Route path='/vehicles/edit/:vehicleId' element={<VehicleFormPage />} />
                <Route path="/vehicles/:vehicleId/maintenances" element={<VehicleMaintenancesPage />} />
                <Route path="/vehicles/:vehicleId/maintenances/:maintenanceId" element={<VehicleMaintenanceDetailPage />} />
                <Route path ='/vehicles/:vehicleId/notes' element={<VehicleNotesPage />} />
                <Route path='/vehicles/:vehicleId/notes/new' element={<VehicleNoteForm />} />

                <Route path='/availability' element={<SearchAvailability />} />
                <Route path='/reservations' element={<ReservationList />} />

                <Route path="/dropoff-payment" element={<DropoffPaymentPage />} />
                <Route path='/success' element={<SuccessPaymentPage />} />
                <Route path='/cancel' element={<CancelPaymentPage />} />
            </Routes>
        </BrowserRouter>
    );
}