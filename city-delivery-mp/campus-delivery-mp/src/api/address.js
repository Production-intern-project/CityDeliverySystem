import { get, post, put, del } from '@/utils/request'

export function getBuildingList(page = 1, size = 100) {
  return get('/buildings', { page, size })
}

export function getWarehouseList() {
  return get('/buildings/warehouses')
}

export function getBuildingDetail(buildingId) {
  return get(`/buildings/${buildingId}`)
}
