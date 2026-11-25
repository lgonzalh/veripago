export function buildPaymentWhatsAppMessage(title: string, total: string, paymentUrl: string, merchantPhone: string) {
  const merchantDigits = merchantPhone.replace(/\D/g, '')
  if (merchantDigits.length < 11 || merchantDigits.length > 15) {
    throw new Error('Guarda un WhatsApp válido del comercio antes de compartir el cobro.')
  }
  return `Hola, completa tu pedido de ${title}. Total: ${total}. ${paymentUrl}\nContacto del comercio por WhatsApp: https://wa.me/${merchantDigits}`
}

export function buildCustomerWhatsAppUrl(customerPhone: string, message: string) {
  const customerDigits = customerPhone.replace(/\D/g, '')
  if (customerDigits.length < 11 || customerDigits.length > 15) {
    throw new Error('Ingresa un WhatsApp válido para el cliente.')
  }
  return `https://wa.me/${customerDigits}?text=${encodeURIComponent(message)}`
}
