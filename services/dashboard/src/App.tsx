import { Route, Routes, useLocation } from "react-router-dom";
import { Sidebar } from "./components/layout/Sidebar";
import { Header } from "./components/layout/Header";
import { DashboardPage } from "./pages/DashboardPage";
import { AlertsPage } from "./pages/AlertsPage";
import { AlertDetailsPage } from "./pages/AlertDetailsPage";
import { SystemPage } from "./pages/SystemPage";

const titles: Record<string, string> = {
  "/": "Overview",
  "/alerts": "Alerts",
  "/system": "System"
};

function pageTitle(pathname: string): string {
  if (titles[pathname]) return titles[pathname];
  if (pathname.startsWith("/alerts/")) return "Alert details";
  return "AlertFlow";
}

export default function App() {
  const location = useLocation();

  return (
    <div className="flex min-h-screen">
      <Sidebar />
      <div className="flex-1">
        <Header title={pageTitle(location.pathname)} />
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/alerts" element={<AlertsPage />} />
          <Route path="/alerts/:id" element={<AlertDetailsPage />} />
          <Route path="/system" element={<SystemPage />} />
        </Routes>
      </div>
    </div>
  );
}
