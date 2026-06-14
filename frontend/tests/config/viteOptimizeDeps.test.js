import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'

const configSource = readFileSync(new URL('../../vite.config.js', import.meta.url), 'utf8')

test('vite pre-optimizes Element Plus dependencies used by the caregiver shell', () => {
  const requiredDeps = [
    'element-plus/es/components/dropdown/style/index',
    'element-plus/es/components/breadcrumb/style/index',
    'element-plus/es/components/menu/style/index',
    'element-plus/es/components/menu-item/style/index',
    'element-plus/es/components/loading/style/index',
    'element-plus/es/components/table/style/index',
    'element-plus/es/components/card/style/index',
  ]

  assert.equal(configSource.includes('optimizeDeps'), true)
  for (const dep of requiredDeps) {
    assert.equal(configSource.includes(dep), true, `${dep} should be pre-optimized`)
  }
})
