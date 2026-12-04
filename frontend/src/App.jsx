import { useCallback, useEffect, useState } from 'react'
import './App.css'

const API_URL = '/api/products'

const EMPTY_FORM = {
  sku: '',
  name: '',
  description: '',
  quantity: '0',
  price: '',
}

async function getErrorMessage(response) {
  try {
    const data = await response.json()
    return data.detail || data.message || data.title || `HTTP ${response.status}`
  } catch {
    return `HTTP ${response.status}`
  }
}

function App() {
  const [products, setProducts] = useState([])
  const [form, setForm] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState(null)

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  // Load products from Backend
  const loadProducts = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await fetch(API_URL)

      if (!response.ok) {
        throw new Error(await getErrorMessage(response))
      }

      const data = await response.json()
      setProducts(data)
    } catch (err) {
      setError(`Не вдалося завантажити товари: ${err.message}`)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadProducts()
  }, [loadProducts])

  // Handle form input changes
  function handleChange(event) {
    const { name, value } = event.target

    setForm((current) => ({
      ...current,
      [name]: value,
    }))
  }

  // Reset the form
  function resetForm() {
    setForm(EMPTY_FORM)
    setEditingId(null)
    setError('')
    setSuccess('')
  }

  // Create or update a product
  async function handleSubmit(event) {
    event.preventDefault()

    setSaving(true)
    setError('')
    setSuccess('')

    const isEditing = editingId !== null

    const payload = {
      sku: form.sku.trim(),
      name: form.name.trim(),
      description: form.description.trim() || null,
      quantity: Number(form.quantity),
      price: form.price,
    }

    const url = isEditing
        ? `${API_URL}/${editingId}`
        : API_URL

    try {
      const response = await fetch(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      if (!response.ok) {
        throw new Error(await getErrorMessage(response))
      }

      await loadProducts()

      setForm(EMPTY_FORM)
      setEditingId(null)

      setSuccess(
          isEditing
              ? 'Товар успішно оновлено.'
              : 'Товар успішно створено.',
      )
    } catch (err) {
      setError(`Не вдалося зберегти товар: ${err.message}`)
    } finally {
      setSaving(false)
    }
  }

  // Fill the form with an existing product
  function handleEdit(product) {
    setForm({
      sku: product.sku,
      name: product.name,
      description: product.description ?? '',
      quantity: String(product.quantity),
      price: String(product.price),
    })

    setEditingId(product.id)
    setError('')
    setSuccess('')

    window.scrollTo({
      top: 0,
      behavior: 'smooth',
    })
  }

  // Delete a product
  async function handleDelete(id) {
    const confirmed = window.confirm(
        'Ви дійсно хочете видалити цей товар?',
    )

    if (!confirmed) {
      return
    }

    setError('')
    setSuccess('')

    try {
      const response = await fetch(`${API_URL}/${id}`, {
        method: 'DELETE',
      })

      if (!response.ok) {
        throw new Error(await getErrorMessage(response))
      }

      if (editingId === id) {
        setForm(EMPTY_FORM)
        setEditingId(null)
      }

      await loadProducts()
      setSuccess('Товар успішно видалено.')
    } catch (err) {
      setError(`Не вдалося видалити товар: ${err.message}`)
    }
  }

  return (
      <main className="app-container">
        <header className="app-header">
          <div>
            <h1>Warehouse Management System</h1>
            <p>Управління товарами на складі</p>
          </div>

          <button
              type="button"
              className="refresh-button"
              onClick={loadProducts}
              disabled={loading}
          >
            Оновити список
          </button>
        </header>

        {error && (
            <div className="message error-message" role="alert">
              {error}
            </div>
        )}

        {success && (
            <div className="message success-message" role="status">
              {success}
            </div>
        )}

        <section className="form-section">
          <h2>
            {editingId !== null
                ? `Редагування товару #${editingId}`
                : 'Додати новий товар'}
          </h2>

          <form onSubmit={handleSubmit} className="product-form">
            <div className="form-field">
              <label htmlFor="sku">SKU (код товару)</label>
              <input
                  id="sku"
                  name="sku"
                  type="text"
                  value={form.sku}
                  onChange={handleChange}
                  maxLength={64}
                  required
              />
            </div>

            <div className="form-field">
              <label htmlFor="name">Назва товару</label>
              <input
                  id="name"
                  name="name"
                  type="text"
                  value={form.name}
                  onChange={handleChange}
                  required
              />
            </div>

            <div className="form-field full-width">
              <label htmlFor="description">Опис</label>
              <textarea
                  id="description"
                  name="description"
                  value={form.description}
                  onChange={handleChange}
                  rows={3}
              />
            </div>

            <div className="form-field">
              <label htmlFor="quantity">Кількість</label>
              <input
                  id="quantity"
                  name="quantity"
                  type="number"
                  min="0"
                  step="1"
                  value={form.quantity}
                  onChange={handleChange}
                  required
              />
            </div>

            <div className="form-field">
              <label htmlFor="price">Ціна</label>
              <input
                  id="price"
                  name="price"
                  type="number"
                  min="0"
                  step="0.01"
                  value={form.price}
                  onChange={handleChange}
                  required
              />
            </div>

            <div className="form-actions full-width">
              <button
                  type="submit"
                  className="primary-button"
                  disabled={saving}
              >
                {saving
                    ? 'Збереження...'
                    : editingId !== null
                        ? 'Зберегти зміни'
                        : 'Додати товар'}
              </button>

              {editingId !== null && (
                  <button
                      type="button"
                      className="secondary-button"
                      onClick={resetForm}
                  >
                    Скасувати
                  </button>
              )}
            </div>
          </form>
        </section>

        <section className="products-section">
          <h2>Список товарів</h2>

          {loading ? (
              <p className="status-message">Завантаження товарів...</p>
          ) : products.length === 0 ? (
              <p className="status-message">
                Товарів поки немає. Додайте перший товар.
              </p>
          ) : (
              <div className="table-container">
                <table>
                  <thead>
                  <tr>
                    <th>ID</th>
                    <th>SKU</th>
                    <th>Назва</th>
                    <th>Опис</th>
                    <th>Кількість</th>
                    <th>Ціна</th>
                    <th>Дії</th>
                  </tr>
                  </thead>

                  <tbody>
                  {products.map((product) => (
                      <tr key={product.id}>
                        <td>{product.id}</td>
                        <td>{product.sku}</td>
                        <td>{product.name}</td>
                        <td>{product.description || '—'}</td>
                        <td>{product.quantity}</td>
                        <td>{Number(product.price).toFixed(2)}</td>
                        <td>
                          <div className="table-actions">
                            <button
                                type="button"
                                className="edit-button"
                                onClick={() => handleEdit(product)}
                            >
                              Редагувати
                            </button>

                            <button
                                type="button"
                                className="delete-button"
                                onClick={() => handleDelete(product.id)}
                            >
                              Видалити
                            </button>
                          </div>
                        </td>
                      </tr>
                  ))}
                  </tbody>
                </table>
              </div>
          )}
        </section>
      </main>
  )
}

export default App