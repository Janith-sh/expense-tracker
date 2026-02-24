<template>
  <div class="add-expense-layout">
    <div class="overlay" :class="{ active: sidebarOpen }" @click="toggleSidebar"></div>
    <Sidebar ref="sidebarRef" />
    <main class="content">
      <TopBar @toggle-sidebar="toggleSidebar" />
      <div class="card form">
        <h2>Add Expense</h2>

        <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
        <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>

        <input v-model="expense.title" placeholder="Title" />
        <input v-model="expense.amount" type="number" placeholder="Amount" step="0.01" />

        <select v-model="expense.category">
          <option value="">Select Category</option>
          <option value="Food">🍔 Food & Dining</option>
          <option value="Travel">🚗 Travel & Transport</option>
          <option value="Bills">💡 Bills & Utilities</option>
          <option value="Entertainment">🎮 Entertainment</option>
          <option value="Health">🏥 Health & Fitness</option>
          <option value="Education">📚 Education</option>
          <option value="Shopping">🛍️ Shopping</option>
          <option value="Groceries">🛒 Groceries</option>
          <option value="Rent">🏠 Rent & Housing</option>
          <option value="Insurance">🛡️ Insurance</option>
          <option value="Investment">💰 Investment & Savings</option>
          <option value="Personal">👤 Personal Care</option>
          <option value="Gifts">🎁 Gifts & Donations</option>
          <option value="Other">📦 Other</option>
        </select>

        <input v-model="expense.date" type="date" />

        <button @click="addExpense" :disabled="isLoading">
          {{ isLoading ? 'Adding...' : 'Add Expense' }}
        </button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import Sidebar from '../components/layout/Sidebar.vue'
import TopBar from '../components/layout/TopBar.vue'
import api from '../../services/api'

const sidebarRef = ref(null)
const sidebarOpen = ref(false)
const isLoading = ref(false)
const successMessage = ref('')
const errorMessage = ref('')

const expense = reactive({
  title: '',
  amount: '',
  category: '',
  date: new Date().toISOString().split('T')[0]
})

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value
  if (sidebarRef.value) {
    sidebarRef.value.isOpen = sidebarOpen.value
  }
}

const resetForm = () => {
  expense.title = ''
  expense.amount = ''
  expense.category = ''
  expense.date = new Date().toISOString().split('T')[0]
}

const addExpense = async () => {
  // Validation
  if (!expense.title || !expense.amount || !expense.category || !expense.date) {
    errorMessage.value = 'Please fill in all fields'
    return
  }

  isLoading.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await api.post('/expenses', {
      title: expense.title,
      amount: parseFloat(expense.amount),
      category: expense.category,
      date: expense.date
    })

    successMessage.value = 'Expense added successfully!'
    resetForm()

    // Clear success message after 3 seconds
    setTimeout(() => {
      successMessage.value = ''
    }, 3000)

  } catch (error) {
    errorMessage.value = error.response?.data?.error || 'Failed to add expense'
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.add-expense-layout {
  display: flex;
  min-height: 100vh;
  position: relative;
}

.content {
  flex: 1;
  padding: 30px;
  margin-left: 260px;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 12px;
}

.form {
  max-width: 400px;
}

.success-message {
  background-color: #d4edda;
  color: #155724;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid #c3e6cb;
}

.error-message {
  background-color: #f8d7da;
  color: #721c24;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid #f5c6cb;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Overlay for mobile */
.overlay {
  display: none;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.3s ease;
}

.overlay.active {
  display: block;
  opacity: 1;
  pointer-events: all;
}

/* Responsive Styles */
@media (max-width: 1024px) {
  .content {
    padding: 20px;
    margin-left: 0;
  }
}

@media (max-width: 768px) {
  .content {
    padding: 16px;
  }

  .form {
    max-width: 100%;
  }

  .card h2 {
    font-size: 20px;
  }
}

@media (max-width: 640px) {
  .content {
    padding: 12px;
  }

  .card {
    padding: 16px;
  }

  input, select, button {
    font-size: 14px;
    padding: 12px;
  }
  
  button {
    min-height: 48px;
    font-size: 16px;
  }
}
</style>
