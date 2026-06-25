export class WebSocketClient {
  constructor(url) {
    this.url = url
    this.socket = null
    this.listeners = {}
  }

  connect() {
    return new Promise((resolve, reject) => {
      this.socket = new WebSocket(this.url)
      
      this.socket.onopen = () => resolve()
      
      this.socket.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          this.notify(data.type, data)
        } catch (e) {
          console.error('WebSocket message parse error:', e)
        }
      }
      
      this.socket.onerror = reject
      
      this.socket.onclose = () => {
        setTimeout(() => this.connect(), 5000)
      }
    })
  }

  on(type, callback) {
    if (!this.listeners[type]) {
      this.listeners[type] = []
    }
    this.listeners[type].push(callback)
  }

  notify(type, data) {
    if (this.listeners[type]) {
      this.listeners[type].forEach(callback => callback(data))
    }
  }

  send(data) {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(data))
    }
  }

  disconnect() {
    if (this.socket) {
      this.socket.close()
      this.socket = null
    }
  }
}