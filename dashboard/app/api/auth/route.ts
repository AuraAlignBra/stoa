import { NextResponse } from 'next/server'
import { createHmac, timingSafeEqual } from 'node:crypto'
import { AUTH_PASSWORD } from '@/lib/config'
import { createHash } from 'node:crypto'

export const dynamic = 'force-dynamic'
const COOKIE = 'blackforge_session'
function sessionToken() {
  if (!AUTH_PASSWORD) return ''
  return createHmac('sha256', AUTH_PASSWORD).update('BLACKFORGE_SESSION_V1').digest('hex')
}
function isAuthenticated(request: Request) {
  const expected = sessionToken()
  if (!expected) return false
  const token = (request.headers.get('cookie') || '').split(';').map(v => v.trim()).find(v => v.startsWith(COOKIE + '='))?.slice(COOKIE.length + 1) || ''
  const a = Buffer.from(token), b = Buffer.from(expected)
  return a.length === b.length && timingSafeEqual(a, b)
}
export async function GET(request: Request) {
  return NextResponse.json({ authenticated: isAuthenticated(request), configured: Boolean(AUTH_PASSWORD) })
}
export async function POST(request: Request) {
  if (!AUTH_PASSWORD) return NextResponse.json({ authenticated: false, error: 'Set AUTH_PASSWORD before enabling the workspace.' }, { status: 503 })
  try {
    const body = await request.json()
    if (typeof body.password !== 'string' || body.password.length > 1024 || !timingSafeEqual(createHash('sha256').update(body.password).digest(), createHash('sha256').update(AUTH_PASSWORD).digest())) {
      return NextResponse.json({ authenticated: false, error: 'Invalid password' }, { status: 401, headers: { 'Cache-Control': 'no-store' } })
    }
    const response = NextResponse.json({ authenticated: true })
    response.headers.set('Cache-Control', 'no-store')
    response.cookies.set(COOKIE, sessionToken(), {
      httpOnly: true,
      secure: process.env.NODE_ENV === 'production',
      sameSite: 'strict',
      path: '/',
      maxAge: 60 * 60 * 12,
    })
    return response
  } catch {
    return NextResponse.json({ authenticated: false, error: 'Invalid request' }, { status: 400 })
  }
}

export async function DELETE() {
  const response = NextResponse.json({ authenticated: false })
  response.cookies.set(COOKIE, '', { httpOnly: true, secure: process.env.NODE_ENV === 'production', sameSite: 'strict', path: '/', maxAge: 0 })
  response.headers.set('Cache-Control', 'no-store')
  return response
}
