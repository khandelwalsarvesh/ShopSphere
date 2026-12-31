import { Link } from "react-router-dom";
export default function NotFound() {
  return <div className="empty-state large"><div className="eyebrow">404</div><h1>Page not found</h1><Link className="button button-primary" to="/">Go home</Link></div>;
}
