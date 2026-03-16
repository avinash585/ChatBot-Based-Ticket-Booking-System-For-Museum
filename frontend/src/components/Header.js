import { Link, useLocation } from 'react-router-dom';
import styled from 'styled-components';
import { useTranslation } from 'react-i18next';

const HeaderContainer = styled.header`
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  padding: 1rem 2rem;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M20,80 Q30,60 40,80 T60,80 T80,80" fill="none" stroke="%23ffffff" stroke-width="0.5" opacity="0.1"/></svg>');
    opacity: 0.3;
    pointer-events: none;
  }
`;

const Nav = styled.nav`
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
`;

const Logo = styled(Link)`
  color: white;
  font-size: 1.3rem;
  font-weight: 600;
  text-decoration: none;
  letter-spacing: 0.5px;
  
  &:hover {
    opacity: 0.9;
  }
`;

const NavLinks = styled.div`
  display: flex;
  gap: 1rem;
  align-items: center;
`;

const NavButton = styled(Link)`
  color: white;
  text-decoration: none;
  font-weight: 500;
  padding: 0.6rem 1.5rem;
  border-radius: 25px;
  transition: all 0.3s ease;
  background: ${props => props.$active ? 'rgba(255, 255, 255, 0.25)' : 'rgba(255, 255, 255, 0.1)'};
  border: 1px solid rgba(255, 255, 255, 0.2);
  font-size: 0.95rem;
  
  &:hover {
    background: rgba(255, 255, 255, 0.25);
    transform: translateY(-1px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  }
  
  ${props => props.$active && `
    background: rgba(255, 255, 255, 0.3);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  `}
`;

const LanguageSelector = styled.select`
  background: rgba(255, 255, 255, 0.15);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.25);
  padding: 0.6rem 1.2rem;
  border-radius: 25px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  
  option {
    background: #6b9b6b;
    color: white;
  }
  
  &:hover {
    background: rgba(255, 255, 255, 0.25);
    transform: translateY(-1px);
  }
  
  &:focus {
    outline: none;
    box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.3);
  }
`;

function Header() {
  const location = useLocation();
  const { i18n, t } = useTranslation();

  const changeLanguage = (e) => {
    i18n.changeLanguage(e.target.value);
  };

  return (
    <HeaderContainer>
      <Nav>
        <Logo to="/">National Science Museum</Logo>
        <NavLinks>
          <NavButton to="/" $active={location.pathname === '/'}>
            {t('nav_chatbot') || 'Chatbot'}
          </NavButton>
          <NavButton to="/tickets" $active={location.pathname === '/tickets'}>
            {t('nav_tickets') || 'Tickets'}
          </NavButton>
          <NavButton to="/booking" $active={location.pathname === '/booking'}>
            {t('nav_booking') || 'Booking'}
          </NavButton>
          <NavButton to="/admin" $active={location.pathname === '/admin'}>
            {t('nav_admin') || 'Admin'}
          </NavButton>
          <LanguageSelector onChange={changeLanguage} defaultValue={i18n.language}>
            <option value="en">English</option>
            <option value="es">Español</option>
            <option value="fr">Français</option>
            <option value="hi">हिन्दी</option>
          </LanguageSelector>
        </NavLinks>
      </Nav>
    </HeaderContainer>
  );
}

export default Header;
