import fs from 'node:fs'
import path from 'node:path'
import { randomUUID } from 'node:crypto'

export type RecordKind = 'opportunity' | 'customer' | 'experiment' | 'product' | 'asset'
export type ForgeRecord = {
  id: string
  kind: RecordKind
  title: string
  description: string
  status: string
  evidence: string[]
  tags: string[]
  createdAt: string
  updatedAt: string
  data: Record<string, string | number | boolean>
}
const dir = path.join(process.env.BLACKFORGE_DATA_DIR || process.cwd(), '.blackforge')
const file = path.join(dir, 'workspace.json')

function read(): { version: 1; records: ForgeRecord[] } {
  try {
    const x = JSON.parse(fs.readFileSync(file, 'utf8'))
    if (x.version !== 1 || !Array.isArray(x.records)) return { version: 1, records: [] }
    return { version: 1, records: x.records }
  } catch {
    return { version: 1, records: [] }
  }
}
function write(x: { version: 1; records: ForgeRecord[] }) {
  fs.mkdirSync(dir, { recursive: true, mode: 0o700 })
  const tmp = file + '.' + randomUUID() + '.tmp'
  fs.writeFileSync(tmp, JSON.stringify(x, null, 2), { mode: 0o600 })
  fs.renameSync(tmp, file)
}
const kinds: RecordKind[] = ['opportunity', 'customer', 'experiment', 'product', 'asset']
function strings(value: unknown, max: number): string[] {
  return Array.isArray(value) ? value.filter((v): v is string => typeof v === 'string').slice(0, max) : []
}
function safeData(value: unknown): ForgeRecord['data'] {
  if (!value || typeof value !== 'object' || Array.isArray(value)) return {}
  return Object.fromEntries(Object.entries(value).filter(([k, v]) =>
    k.length <= 80 && (typeof v === 'string' || typeof v === 'number' && Number.isFinite(v) || typeof v === 'boolean')
  ).slice(0, 100))
}
export function listRecords() {
  return read().records.sort((a, b) => b.updatedAt.localeCompare(a.updatedAt))
}
export function createRecord(input: Partial<ForgeRecord> & { kind: RecordKind; title: string }) {
  const now = new Date().toISOString()
  const item: ForgeRecord = {
    id: randomUUID(), kind: input.kind, title: input.title.trim(),
    description: (input.description || '').trim().slice(0, 10000),
    status: (input.status || 'new').slice(0, 40),
    evidence: strings(input.evidence, 30), tags: strings(input.tags, 20),
    createdAt: now, updatedAt: now, data: safeData(input.data),
  }
  const x = read()
  if (x.records.length >= 10000) throw new Error('Workspace record limit reached (10,000). Export a backup before adding more.')
  x.records.push(item)
  write(x)
  return item
}
export function updateRecord(id: string, patch: Partial<Pick<ForgeRecord, 'title' | 'description' | 'status' | 'evidence' | 'tags' | 'data'>>) {
  const x = read(), item = x.records.find(r => r.id === id)
  if (!item) return null
  if (typeof patch.title === 'string' && patch.title.trim()) item.title = patch.title.trim().slice(0, 160)
  if (typeof patch.description === 'string') item.description = patch.description.trim().slice(0, 10000)
  if (typeof patch.status === 'string') item.status = patch.status.slice(0, 40)
  if (Array.isArray(patch.evidence)) item.evidence = strings(patch.evidence, 30)
  if (Array.isArray(patch.tags)) item.tags = strings(patch.tags, 20)
  if (patch.data && typeof patch.data === 'object') item.data = safeData(patch.data)
  item.updatedAt = new Date().toISOString()
  write(x)
  return item
}
export function deleteRecord(id: string) {
  const x = read(), n = x.records.length
  x.records = x.records.filter(r => r.id !== id)
  if (n === x.records.length) return false
  write(x)
  return true
}
export function restoreRecords(raw: unknown) {
  if (!raw || typeof raw !== 'object' || (raw as any).format !== 'blackforge-export-v1' || !Array.isArray((raw as any).records)) {
    throw new Error('Invalid Black Forge backup format.')
  }
  const source = (raw as any).records as unknown[]
  if (source.length > 10000) throw new Error('Backup exceeds the 10,000 record limit.')
  const now = new Date().toISOString()
  const ids = new Set<string>()
  const records = source.map((value, index): ForgeRecord => {
    if (!value || typeof value !== 'object') throw new Error(`Invalid record at row ${index + 1}.`)
    const v = value as Record<string, unknown>
    if (!kinds.includes(v.kind as RecordKind) || typeof v.title !== 'string' || v.title.trim().length < 2 || v.title.length > 160) {
      throw new Error(`Invalid record type or title at row ${index + 1}.`)
    }
    const id = typeof v.id === 'string' && v.id.length <= 80 ? v.id : randomUUID()
    if (ids.has(id)) throw new Error(`Duplicate record ID at row ${index + 1}.`)
    ids.add(id)
    const validDate = (s: unknown) => typeof s === 'string' && !Number.isNaN(Date.parse(s)) ? s : now
    return {
      id, kind: v.kind as RecordKind, title: v.title.trim(),
      description: typeof v.description === 'string' ? v.description.slice(0, 10000) : '',
      status: typeof v.status === 'string' ? v.status.slice(0, 40) : 'new',
      evidence: strings(v.evidence, 30), tags: strings(v.tags, 20),
      createdAt: validDate(v.createdAt), updatedAt: validDate(v.updatedAt),
      data: safeData(v.data),
    }
  })
  write({ version: 1, records })
  return records.length
}
