export function pickData(response) {
  if (response && typeof response === 'object' && 'data' in response) {
    return response.data
  }
  return response
}

export function pickList(response) {
  const data = pickData(response)
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.records)) return data.records
  if (Array.isArray(data?.list)) return data.list
  if (Array.isArray(data?.rows)) return data.rows
  return []
}

export function pickTotal(response, fallback = 0) {
  const data = pickData(response)
  return Number(data?.total ?? data?.count ?? fallback)
}
