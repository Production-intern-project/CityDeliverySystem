/**
 * 建筑和仓库接口 - 城市配送版本
 * 对接后端 /api/buildings/*
 */
import { get } from '@/utils/request'

export function getBuildingList() {
  return get('/buildings')
}

export function getWarehouseList() {
  return get('/buildings/warehouses')
}

export function getBuildingDetail(id) {
  return get(`/buildings/${id}`)
}

export function searchBuildingByName(name) {
  return get('/buildings/search', { name })
}

export function findNearestBuilding(x, y) {
  return get('/buildings/nearest', { x, y })
}