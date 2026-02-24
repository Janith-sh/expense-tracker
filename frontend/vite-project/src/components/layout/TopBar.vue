<template>
  <header class="topbar">
    <button class="hamburger-menu" @click="$emit('toggle-sidebar')">
      <span></span>
      <span></span>
      <span></span>
    </button>
    
    <div class="topbar-left">
      <div class="greeting-section">
        <h2 class="greeting">{{ greeting }}</h2>
      </div>
    </div>

    <div class="topbar-right">
      <!-- Date Display -->
      <div class="date-display">
        <div class="date-card">
          <div class="date-icon">📅</div>
          <div class="date-content">
            <div class="date-day">{{ currentDay }}</div>
            <div class="date-full">{{ formattedDate }}</div>
          </div>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="quick-stat">
        <span class="stat-label">Today's Total</span>
        <span class="stat-value">Rs. {{ todayTotal.toLocaleString() }}</span>
      </div>

      <!-- User Menu -->
      <div class="user-menu" @click="toggleUserMenu">
        <div class="user-avatar">
          {{ userInitials }}
        </div>
        <span class="user-name">{{ userName }}</span>
        <span class="dropdown-arrow">▼</span>
        
        <div v-if="showUserMenu" class="user-dropdown">
          <div class="user-info">
            <strong>{{ userName }}</strong>
            <span class="user-email">{{ userEmail }}</span>
          </div>
          <hr>
          <button @click="handleLogout" class="logout-btn">
            <span>🚪</span> Logout
          </button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../../composables/useAuth'
import api from '../../../services/api'

defineEmits(['toggle-sidebar'])

const router = useRouter()
const { user, logout } = useAuth()

const todayTotal = ref(0)
const showUserMenu = ref(false)

const currentHour = new Date().getHours()
const greeting = computed(() => {
  if (currentHour < 12) return 'Good Morning'
  if (currentHour < 18) return 'Good Afternoon'
  return 'Good Evening'
})

const currentDay = computed(() => {
  const date = new Date()
  return date.toLocaleDateString('en-US', { weekday: 'short' })
})

const formattedDate = computed(() => {
  const date = new Date()
  return date.toLocaleDateString('en-US', { 
    month: 'short', 
    day: 'numeric',
    year: 'numeric'
  })
})

const userName = computed(() => user.value?.name || 'User')
const userEmail = computed(() => user.value?.email || '')
const userInitials = computed(() => {
  const name = userName.value
  return name.split(' ').map(n => n[0]).join('').toUpperCase()
})

// Fetch today's expenses total
const fetchTodayTotal = async () => {
  try {
    const response = await api.get('/expenses')
    const today = new Date().toISOString().split('T')[0]
    
    const todayExpenses = response.data.filter(expense => {
      return expense.date === today
    })
    
    todayTotal.value = todayExpenses.reduce((sum, expense) => sum + expense.amount, 0)
  } catch (error) {
    console.error('Error fetching today\'s total:', error)
  }
}

const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value
}

const handleLogout = () => {
  logout()
  router.push('/login')
}

// Close dropdown when clicking outside
const handleClickOutside = (event) => {
  const userMenu = event.target.closest('.user-menu')
  if (!userMenu) {
    showUserMenu.value = false
  }
}

onMounted(() => {
  fetchTodayTotal()
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 16px 0;
  gap: 24px;
  flex-wrap: wrap;
}

/* Left Section */
.topbar-left {
  flex: 1;
  min-width: 250px;
}

.greeting-section {
  display: flex;
  align-items: center;
  gap: 24px;
}

.greeting {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-dark);
  margin: 0;
}

.date-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-light);
  font-size: 14px;
  font-weight: 500;
}

/* Right Section */
.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* Date Display */
.date-display {
  display: flex;
  align-items: center;
}

.date-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.date-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.date-card .date-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.date-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.date-day {
  font-size: 12px;
  font-weight: 600;
  color: var(--primary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.date-full {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-dark);
  letter-spacing: -0.3px;
}

/* Quick Stat */
.quick-stat {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  padding: 8px 16px;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  border-radius: 10px;
  color: white;
}

.stat-label {
  font-size: 11px;
  opacity: 0.9;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
}

/* User Menu */
.user-menu {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  min-width: 150px;
}

.user-menu:hover {
  background: #f9fafb;
  border-color: #d1d5db;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 14px;
}

.user-name {
  font-weight: 500;
  color: var(--text-dark);
  flex: 1;
  font-size: 14px;
}

.dropdown-arrow {
  font-size: 10px;
  color: var(--text-light);
  transition: transform 0.2s;
}

.user-menu:hover .dropdown-arrow {
  transform: rotate(180deg);
}

.user-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  min-width: 200px;
  z-index: 1000;
  overflow: hidden;
}

.user-info {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-info strong {
  color: var(--text-dark);
  font-size: 14px;
}

.user-email {
  color: var(--text-light);
  font-size: 12px;
}

.user-dropdown hr {
  margin: 0;
  border: none;
  border-top: 1px solid #f3f4f6;
}

.logout-btn {
  width: 100%;
  padding: 12px 16px;
  background: transparent;
  border: none;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #dc2626;
  cursor: pointer;
  transition: background 0.2s;
}

.logout-btn:hover {
  background: #fef2f2;
}

@media (max-width: 768px) {
  .topbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .topbar-right {
    width: 100%;
    flex-wrap: wrap;
  }

  .date-display {
    order: 1;
    width: 100%;
  }

  .date-card {
    width: 100%;
    justify-content: space-between;
  }

  .quick-stat {
    width: 100%;
  }

  .user-menu {
    width: 100%;
    justify-content: space-between;
  }

  .user-dropdown {
    right: auto;
    left: 0;
    width: 100%;
  }

  .greeting-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .greeting {
    font-size: 24px;
  }
}

@media (max-width: 1024px) {
  .greeting-section {
    gap: 16px;
  }

  .greeting {
    font-size: 26px;
  }
}
</style>
