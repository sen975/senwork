const PLACEHOLDER_IMAGE = '/placeholder.jpg'

export function parseProductImages(images) {
  if (!images) {
    return []
  }

  try {
    const list = JSON.parse(images)
    return Array.isArray(list) ? list.filter(Boolean) : []
  } catch {
    return []
  }
}

export function getProductMainImage(images) {
  return parseProductImages(images)[0] || PLACEHOLDER_IMAGE
}

export function getProductPreviewImages(images) {
  const list = parseProductImages(images)
  return list.length > 0 ? list : [PLACEHOLDER_IMAGE]
}
