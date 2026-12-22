import { defineStore } from 'pinia'

let seq = 0
export const useToast = defineStore('toast', {
  state: () => ({ items: [] }),
  actions: {
    show(message, type = 'info') {
      const id = ++seq
      this.items.push({ id, message, type })
      setTimeout(() => (this.items = this.items.filter((t) => t.id !== id)), 2600)
    },
  },
})
