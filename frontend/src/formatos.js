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
