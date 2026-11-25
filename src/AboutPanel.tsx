import { Globe2, Mail } from 'lucide-react'
import creatorPhoto from '../assets/luis.jpg'
import githubLogo from '../assets/github.png'
import linkedInLogo from '../assets/linkedin.png'
import outlookLogo from '../assets/outlook.png'
import whatsappLogo from '../assets/whatsapp.png'

const contacts = [
  { label: 'Sitio web', image: '', href: 'https://lantonium.com/acerca' },
  { label: 'GitHub', image: githubLogo, href: 'https://github.com/lgonzalh' },
  { label: 'LinkedIn', image: linkedInLogo, href: 'https://www.linkedin.com/in/lantonium/' },
  { label: 'WhatsApp', image: whatsappLogo, href: 'https://wa.me/573246864991' },
  { label: 'Email', image: outlookLogo, href: 'mailto:lgonzalh@outlook.com' },
]

export default function AboutPanel() {
  return <main className="about-page">
    <header className="about-creator">
      <div className="eyebrow">ACERCA DE</div>
      <img src={creatorPhoto} alt="Luis Gonzalez" />
      <h2>Luis Gonzalez</h2>
      <p>Creador de VeriPago · Lantonium</p>
      <span>VeriPago · Ecosistema de verificación de pagos</span>
    </header>
    <section className="panel about-copy">
      <h3>Sobre VeriPago</h3>
      <p>VeriPago ayuda a los comercios a cobrar directamente con Nequi, DaviPlata o Bre-B y a seguir cada pedido desde un solo lugar.</p>
      <p>La app verifica los pagos recibidos y anuncia su confirmación en voz alta para que puedas entregar con confianza.</p>
      <p>Desarrollada por Lantonium para facilitar la gestión de cobros, pedidos y entregas de los comercios.</p>
    </section>
    <section className="panel about-tech">
      <h3>Tecnologías y medios de pago</h3>
      <div>{['Android', 'Kotlin', 'Jetpack Compose', 'Google Sign-In', 'Nequi', 'DaviPlata', 'Bre-B'].map((tag) => <span key={tag}>{tag}</span>)}</div>
    </section>
    <section className="panel about-contact">
      <h3>Contacto</h3>
      <div className="about-contact-grid">{contacts.map((contact) => <a key={contact.label} href={contact.href} target={contact.href.startsWith('mailto:') ? undefined : '_blank'} rel={contact.href.startsWith('mailto:') ? undefined : 'noreferrer'}>
        <span>{contact.image ? <img src={contact.image} alt="" /> : contact.label === 'Email' ? <Mail size={20} /> : <Globe2 size={20} />}</span><b>{contact.label}</b>
      </a>)}</div>
      <p>Para conversar sobre VeriPago o compartir ideas sobre tecnología, puedes escribirme por correo, LinkedIn, GitHub o WhatsApp.</p>
    </section>
    <footer className="about-copyright">© 2021–2026 Luis Gonzalez. Todos los derechos reservados.</footer>
  </main>
}
