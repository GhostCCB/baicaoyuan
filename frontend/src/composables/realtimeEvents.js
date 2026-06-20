export function parseRealtimeMessage(message, fallbackEventType = 'updated') {
  if (!message?.body) {
    return null
  }

  try {
    const payload = JSON.parse(message.body)
    if (payload && typeof payload === 'object' && Object.hasOwn(payload, 'data')) {
      return {
        eventType: payload.eventType || fallbackEventType,
        data: payload.data,
      }
    }
    return {
      eventType: fallbackEventType,
      data: payload,
    }
  } catch {
    return null
  }
}

export function caregiverTasksTopic(caregiverId) {
  return `/topic/caregiver/${caregiverId}/tasks`
}

export function familyMessagesTopic(familyUserId) {
  return `/topic/family/${familyUserId}/messages`
}
