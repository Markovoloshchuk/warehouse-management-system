import { useCallback, useEffect, useState } from 'react'
import './App.css'

const API_URL = '/api/products'
const LOGIN_URL = 'http://localhost:8080/oauth2/authorization/keycloak'
const LOGOUT_URL = 'http://localhost:8080/logout'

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

  const [user, setUser] = useState(null)
  const [csrfToken, setCsrfToken] = useState(null)
  const [authLoading, setAuthLoading] = useState(true)
  const [authError, setAuthError] = useState('')

  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const isAdmin = user?.authorities?.includes('ROLE_ADMIN') ?? false

  // Load CSRF token and current user
  const initializeAuth = useCallback(async () => {
    setAuthLoading(true)
    setAuthError('')

    try {
      const csrfResponse = await fetch('/api/csrf', {
        credentials: 'same-origin',
      })

      if (!csrfResponse.ok) {
        throw new Error(await getErrorMessage(csrfResponse))
      }

      const csrfData = await csrfResponse.json()
      setCsrfToken(csrfData)

      const userResponse = await fetch('/api/auth/me', {
        credentials: 'same-origin',
      })

      if (userResponse.status === 401) {
        setUser(null)
        return
      }

      if (!userResponse.ok) {
        throw new Error(await getErrorMessage(userResponse))
      }

      const userData = await userResponse.json()
      setUser(userData)
    } catch (err) {
      setAuthError(`Помилка авторизації: ${err.message}`)
      setUser(null)
    } finally {
      setAuthLoading(false)
    }
  }, [])

  useEffect(() => {
    initializeAuth()
  }, [initializeAuth])

  // Load products from Backend
  const loadProducts = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await fetch(API_URL, {
        credentials: 'same-origin',
      })

      if (response.status === 401) {
        setUser(null)
        setProducts([])
        return
      }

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
    if (authLoading) {
      return
    }

    if (user) {
      loadProducts()
    } else {
      setProducts([])
      setLoading(false)
    }
  }, [user, authLoading, loadProducts])

  function handleChange(event) {
    const { name, value } = event.target

    setForm((current) => ({
      ...current,
      [name]: value,
    }))
  }

  function resetForm() {
    setForm(EMPTY_FORM)
    setEditingId(null)
    setError('')
    setSuccess('')
  }

  // Create or update a product
  async function handleSubmit(event) {
    event.preventDefault()

    if (!csrfToken) {
      setError('CSRF-токен ще не отримано. Оновіть сторінку.')
      return
    }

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
        credentials: 'same-origin',
        headers: {
          'Content-Type': 'application/json',
          [csrfToken.headerName]: csrfToken.token,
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

  // Delete a product - available only to ADMIN in the UI
  async function handleDelete(id) {
    if (!csrfToken) {
      setError('CSRF-токен ще не отримано. Оновіть сторінку.')
      return
    }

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
        credentials: 'same-origin',
        headers: {
          [csrfToken.headerName]: csrfToken.token,
        },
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

          <div className="auth-panel">
            {authLoading ? (
                <span>Перевірка авторизації...</span>
            ) : user ? (
                <>
                  <div className="auth-user-info">
                    <strong>{user.username}</strong>
                    <span>{user.authorities.join(', ')}</span>
                  </div>

                  <form method="post" action={LOGOUT_URL}>
                    {csrfToken && (
                        <input
                            type="hidden"
                            name={csrfToken.parameterName}
                            value={csrfToken.token}
                        />
                    )}

                    <button
                        type="submit"
                        className="secondary-button"
                        disabled={!csrfToken}
                    >
                      Вийти
                    </button>
                  </form>
                </>
            ) : (
                <button
                    type="button"
                    className="primary-button"
                    onClick={() => window.location.assign(LOGIN_URL)}
                >
                  Увійти через Keycloak
                </button>
            )}
          </div>
        </header>

        {authError && (
            <div className="message error-message" role="alert">
              {authError}
            </div>
        )}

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

        {authLoading ? (
            <p className="status-message">Завантаження...</p>
        ) : !user ? (
            <section className="products-section">
              <h2>Потрібна авторизація</h2>
              <p className="status-message">
                Увійдіть через Keycloak, щоб отримати доступ
                до керування товарами.
              </p>
            </section>
        ) : (
            <>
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
                        disabled={saving || !csrfToken}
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
                <div className="products-header">
                  <h2>Список товарів</h2>

                  <button
                      type="button"
                      className="refresh-button"
                      onClick={loadProducts}
                      disabled={loading}
                  >
                    Оновити список
                  </button>
                </div>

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

                                  {isAdmin && (
                                      <button
                                          type="button"
                                          className="delete-button"
                                          onClick={() => handleDelete(product.id)}
                                      >
                                        Видалити
                                      </button>
                                  )}
                                </div>
                              </td>
                            </tr>
                        ))}
                        </tbody>
                      </table>
                    </div>
                )}
              </section>
            </>
        )}
      </main>
  )
}

export default App