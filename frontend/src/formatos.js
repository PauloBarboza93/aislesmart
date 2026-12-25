// Funções que só mudam a forma de mostrar um valor na tela (sem regra de negócio).

const formatoReal = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const formatoNumero = new Intl.NumberFormat('pt-BR')

// 36.9 → "R$ 36,90"
export function formatarPreco(valor) {
  return formatoReal.format(valor)
}

// (500, "g") → "500 g"; (1.5, "L") → "1,5 L"
export function formatarEmbalagem(quantidade, unidade) {
  return `${formatoNumero.format(quantidade)} ${unidade}`
}

// "2027-05-14" → "14/05/2027". Monta o texto direto, sem new Date(), porque
// new Date("2027-05-14") é lido em UTC e no Brasil (UTC-3) viraria o dia 13.
export function formatarData(dataIso) {
  const [ano, mes, dia] = dataIso.split('-')
  return `${dia}/${mes}/${ano}`
}

// Data e hora que a API manda em UTC (ex.: "2026-12-25T20:14:03Z") → "25/12/2026, 17:14",
// sempre no horário de Brasília. Aqui new Date() está certo, porque o texto tem hora e fuso.
const formatoDataHora = new Intl.DateTimeFormat('pt-BR', {
  dateStyle: 'short',
  timeStyle: 'short',
  timeZone: 'America/Sao_Paulo',
})

export function formatarDataHora(dataHoraIso) {
  return formatoDataHora.format(new Date(dataHoraIso))
}

// A API manda o código do status; a tela mostra o texto (04, seção 6.3).
const textosDoStatus = {
  RECEBIDO: 'Recebido',
  EM_SEPARACAO: 'Em separação',
  SAIU_PARA_ENTREGA: 'Saiu para entrega',
  ENTREGUE: 'Entregue',
  CANCELADO: 'Cancelado',
}

export function textoDoStatus(status) {
  return textosDoStatus[status] ?? status
}

