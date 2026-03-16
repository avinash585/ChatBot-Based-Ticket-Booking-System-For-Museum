import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';

const resources = {
  en: {
    translation: {
      // Header
      museum_name: "National Science Museum",
      nav_chatbot: "Chatbot",
      nav_tickets: "Tickets",
      nav_booking: "Booking",
      nav_admin: "Admin",
      
      // Chatbot
      chatbot_title: "Museum Assistant",
      chatbot_subtitle: "Ask me about tickets, bookings, and museum information",
      welcome_message: "Hello! Welcome to the National Science Museum. I can help you with ticket bookings, pricing, and general information. How can I assist you today?",
      input_placeholder: "Type your message here...",
      send_button: "Send",
      typing_indicator: "Assistant is typing...",
      error_message: "Sorry, I encountered an error. Please try again.",
      
      // Tickets
      available_tickets: "Available Tickets",
      loading_tickets: "Loading tickets...",
      error_loading_tickets: "Error loading tickets. Please try again.",
      no_description: "No description available",
      available: "available",
      sold_out: "Sold Out",
      
      // Booking
      booking_form: "Book Your Tickets",
      customer_details: "Customer Details",
      full_name: "Full Name",
      email: "Email",
      phone: "Phone Number",
      visit_date: "Visit Date",
      select_tickets: "Select Tickets",
      quantity: "Quantity",
      total_amount: "Total Amount",
      book_now: "Book Now",
      booking_success: "Booking successful! Your reference number is:",
      booking_error: "Booking failed. Please try again."
    }
  },
  es: {
    translation: {
      museum_name: "Museo Nacional de Ciencias",
      nav_chatbot: "Chatbot",
      nav_tickets: "Boletos",
      nav_booking: "Reserva",
      
      chatbot_title: "Asistente del Museo",
      chatbot_subtitle: "Pregúntame sobre boletos, reservas e información del museo",
      welcome_message: "¡Hola! Bienvenido al Museo Nacional de Ciencias. Puedo ayudarte con reservas de boletos, precios e información general. ¿Cómo puedo asistirte hoy?",
      input_placeholder: "Escribe tu mensaje aquí...",
      send_button: "Enviar",
      typing_indicator: "El asistente está escribiendo...",
      error_message: "Lo siento, encontré un error. Por favor intenta de nuevo.",
      
      available_tickets: "Boletos Disponibles",
      loading_tickets: "Cargando boletos...",
      error_loading_tickets: "Error al cargar boletos. Por favor intenta de nuevo.",
      no_description: "Sin descripción disponible",
      available: "disponibles",
      sold_out: "Agotado"
    }
  },
  fr: {
    translation: {
      museum_name: "Musée National des Sciences",
      nav_chatbot: "Chatbot",
      nav_tickets: "Billets",
      nav_booking: "Réservation",
      
      chatbot_title: "Assistant du Musée",
      chatbot_subtitle: "Demandez-moi des informations sur les billets, réservations et le musée",
      welcome_message: "Bonjour! Bienvenue au Musée National des Sciences. Je peux vous aider avec les réservations de billets, les prix et les informations générales. Comment puis-je vous aider aujourd'hui?",
      input_placeholder: "Tapez votre message ici...",
      send_button: "Envoyer",
      typing_indicator: "L'assistant tape...",
      error_message: "Désolé, j'ai rencontré une erreur. Veuillez réessayer.",
      
      available_tickets: "Billets Disponibles",
      loading_tickets: "Chargement des billets...",
      error_loading_tickets: "Erreur lors du chargement des billets. Veuillez réessayer.",
      no_description: "Aucune description disponible",
      available: "disponibles",
      sold_out: "Épuisé"
    }
  },
  hi: {
    translation: {
      museum_name: "राष्ट्रीय विज्ञान संग्रहालय",
      nav_chatbot: "चैटबॉट",
      nav_tickets: "टिकट",
      nav_booking: "बुकिंग",
      
      chatbot_title: "संग्रहालय सहायक",
      chatbot_subtitle: "टिकट, बुकिंग और संग्रहालय की जानकारी के लिए मुझसे पूछें",
      welcome_message: "नमस्ते! राष्ट्रीय विज्ञान संग्रहालय में आपका स्वागत है। मैं टिकट बुकिंग, मूल्य निर्धारण और सामान्य जानकारी में आपकी सहायता कर सकता हूं। आज मैं आपकी कैसे सहायता कर सकता हूं?",
      input_placeholder: "यहाँ अपना संदेश टाइप करें...",
      send_button: "भेजें",
      typing_indicator: "सहायक टाइप कर रहा है...",
      error_message: "क्षमा करें, मुझे एक त्रुटि का सामना करना पड़ा। कृपया पुनः प्रयास करें।",
      
      available_tickets: "उपलब्ध टिकट",
      loading_tickets: "टिकट लोड हो रहे हैं...",
      error_loading_tickets: "टिकट लोड करने में त्रुटि। कृपया पुनः प्रयास करें।",
      no_description: "कोई विवरण उपलब्ध नहीं",
      available: "उपलब्ध",
      sold_out: "बिक गया"
    }
  }
};

i18n
  .use(initReactI18next)
  .init({
    resources,
    lng: 'en',
    fallbackLng: 'en',
    interpolation: {
      escapeValue: false
    }
  });

export default i18n;