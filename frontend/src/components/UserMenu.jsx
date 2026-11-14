import { logout, username } from '../auth/keycloak';
import './UserMenu.css';

// Inloggad användare och utloggning, uppe till vänster
function UserMenu() {
  return (
    <div className="user-menu">
      <span className="user-menu__name">{username()}</span>
      <button type="button" className="user-menu__logout" onClick={() => logout()}>
        Logga ut
      </button>
    </div>
  );
}

export default UserMenu;
