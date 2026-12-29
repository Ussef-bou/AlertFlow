import { NavLink } from "react-router-dom";

const links = [
  { to: "/", label: "Overview", end: true },
  { to: "/alerts", label: "Alerts", end: false },
  { to: "/system", label: "System", end: false }
];

export function Sidebar() {
  return (
    <aside className="w-56 shrink-0 border-r border-gray-200 bg-white">
      <div className="px-4 py-4 border-b border-gray-200">
        <span className="text-sm font-semibold text-gray-900">AlertFlow</span>
      </div>
      <nav className="py-2">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            end={link.end}
            className={({ isActive }) =>
              `block px-4 py-2 text-sm border-l-2 ${
                isActive
                  ? "border-accent text-accent bg-blue-50"
                  : "border-transparent text-gray-600 hover:bg-gray-50"
              }`
            }
          >
            {link.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}
