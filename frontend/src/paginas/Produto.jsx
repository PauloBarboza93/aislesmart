import { useParams } from 'react-router'

// Detalhe de um produto (HU-02). O número vem do endereço: /produtos/5 → id "5".
function Produto() {
  const { id } = useParams()

  return (
    <section>
      <h1 className="text-2xl font-bold">Produto {id}</h1>
      <p className="mt-1 text-gray-600">Em construção.</p>
    </section>
  )
}

export default Produto
