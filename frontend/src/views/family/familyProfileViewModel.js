import { healthDetailRoute } from './familyHealthOverviewViewModel.js'

export function profileHealthTrendRoute(elderlyId) {
  return healthDetailRoute('/family/health/history', elderlyId)
}
