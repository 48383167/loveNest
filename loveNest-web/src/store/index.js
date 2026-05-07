import Vue from 'vue'
import Vuex from 'vuex'
import { getAccessToken, getRefreshToken, setTokens, removeTokens, getUser, setUser, removeUser } from '@/utils/auth'
import request from '@/utils/request'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    accessToken: getAccessToken() || '',
    refreshToken: getRefreshToken() || '',
    userInfo: getUser() || null,
    themeColor: '#FF6B9D'
  },
  mutations: {
    SET_TOKEN(state, { accessToken, refreshToken }) {
      state.accessToken = accessToken
      state.refreshToken = refreshToken
      setTokens(accessToken, refreshToken)
    },
    SET_USER(state, user) {
      state.userInfo = user
      setUser(user)
    },
    SET_THEME(state, color) {
      state.themeColor = color
    },
    CLEAR(state) {
      state.accessToken = ''
      state.refreshToken = ''
      state.userInfo = null
      removeTokens()
      removeUser()
    }
  },
  actions: {
    async login({ commit }, { username, password }) {
      const res = await request.post('/auth/login', { username, password })
      const data = res.data
      commit('SET_TOKEN', { accessToken: data.accessToken, refreshToken: data.refreshToken })
      commit('SET_USER', { id: data.userId, username: data.username, nickname: data.nickname, avatar: data.avatar })
      return data
    },
    async register({ commit }, { username, password, nickname }) {
      const res = await request.post('/auth/register', { username, password, nickname })
      const data = res.data
      commit('SET_TOKEN', { accessToken: data.accessToken, refreshToken: data.refreshToken })
      commit('SET_USER', { id: data.userId, username: data.username, nickname: data.nickname, avatar: data.avatar })
      return data
    },
    async refreshToken({ commit, state }) {
      try {
        const res = await request.post('/auth/refresh', { refreshToken: state.refreshToken })
        const data = res.data
        commit('SET_TOKEN', { accessToken: data.accessToken, refreshToken: data.refreshToken })
        return true
      } catch {
        return false
      }
    },
    async fetchProfile({ commit }) {
      const res = await request.get('/user/profile')
      commit('SET_USER', res.data)
    },
    logout({ commit }) {
      commit('CLEAR')
    }
  },
  getters: {
    isLoggedIn: state => !!state.accessToken,
    isBound: () => true
  }
})
