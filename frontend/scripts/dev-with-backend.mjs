import { spawn } from 'node:child_process'
import { existsSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const scriptDir = dirname(fileURLToPath(import.meta.url))
const frontendDir = resolve(scriptDir, '..')
const rootDir = resolve(frontendDir, '..')
const backendDir = resolve(rootDir, 'backend')
const isWindows = process.platform === 'win32'
const backendPort = process.env.SERVER_PORT || '8081'
const frontendPort = process.env.VITE_DEV_SERVER_PORT || '5173'
const healthUrl = `http://127.0.0.1:${backendPort}/api/health`

let backendProcess
let viteProcess

function run(command, args, options = {}) {
  if (isWindows) {
    const commandName = command.includes(' ') ? `"${command}"` : command
    const commandLine = [commandName, ...args].join(' ')
    return spawn('cmd.exe', ['/d', '/s', '/c', commandLine], {
      stdio: options.stdio || 'inherit',
      shell: false,
      windowsHide: false,
      ...options
    })
  }

  return spawn(command, args, {
    stdio: options.stdio || 'inherit',
    shell: false,
    windowsHide: false,
    ...options
  })
}

async function readHealth() {
  try {
    const response = await fetch(healthUrl, { signal: AbortSignal.timeout(3000) })
    if (!response.ok) return null
    return await response.json()
  } catch {
    return null
  }
}

async function waitForBackend(timeoutMs = 90000) {
  const deadline = Date.now() + timeoutMs
  while (Date.now() < deadline) {
    const health = await readHealth()
    if (health?.code === 200) {
      return health
    }
    await new Promise(resolve => setTimeout(resolve, 2000))
  }
  return null
}

async function ensureBackend() {
  const existing = await readHealth()
  if (existing?.code === 200) {
    return existing
  }

  const mvnw = resolve(backendDir, isWindows ? 'mvnw.cmd' : 'mvnw')
  if (!existsSync(mvnw)) {
    throw new Error(`Cannot find Maven wrapper: ${mvnw}`)
  }

  console.log(`[dev] Starting backend: ${healthUrl}`)
  backendProcess = run(isWindows ? 'mvnw.cmd' : mvnw, ['spring-boot:run'], { cwd: backendDir })
  const health = await waitForBackend()
  if (!health) {
    throw new Error(`Backend did not become ready. Open ${healthUrl} or check the backend log above.`)
  }
  return health
}

function startVite() {
  console.log(`[dev] Starting frontend: http://127.0.0.1:${frontendPort}`)
  const viteCommand = isWindows ? 'npx.cmd' : 'npx'
  viteProcess = run(viteCommand, ['vite', '--host', '127.0.0.1', '--open', '/'], {
    cwd: frontendDir,
    env: {
      ...process.env,
      VITE_DEV_SERVER_PORT: frontendPort
    }
  })
}

function shutdown() {
  if (viteProcess && !viteProcess.killed) viteProcess.kill()
  if (backendProcess && !backendProcess.killed) backendProcess.kill()
}

process.on('SIGINT', () => {
  shutdown()
  process.exit(130)
})
process.on('SIGTERM', () => {
  shutdown()
  process.exit(143)
})
process.on('exit', shutdown)

try {
  const health = await ensureBackend()
  if (health.data?.database !== 'UP') {
    console.error('[dev] Backend started, but database is not UP.')
    console.error('[dev] Start MySQL, create/import db/init.sql, and check backend/src/main/resources/application-local.yml.')
    shutdown()
    process.exit(1)
  }
  startVite()
} catch (error) {
  console.error(`[dev] ${error.message}`)
  shutdown()
  process.exit(1)
}
