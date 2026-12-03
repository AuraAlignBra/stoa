import { NextRequest, NextResponse } from 'next/server'
async function sessionValid(value:string,password:string) {
  if (!value || !password) return false
  const enc=new TextEncoder()
  const key=await crypto.subtle.importKey('raw',enc.encode(password),{name:'HMAC',hash:'SHA-256'},false,['sign'])
  const sig=await crypto.subtle.sign('HMAC',key,enc.encode('BLACKFORGE_SESSION_V1'))
  const expected=Array.from(new Uint8Array(sig),b=>b.toString(16).padStart(2,'0')).join('')
  if(value.length!==expected.length)return false
  let diff=0;for(let i=0;i<value.length;i++)diff|=value.charCodeAt(i)^expected.charCodeAt(i)
  return diff===0
}
export async function middleware(req:NextRequest) {
  const password=process.env.AUTH_PASSWORD||''
  const token=req.cookies.get('blackforge_session')?.value||''
  if(await sessionValid(token,password))return NextResponse.next()
  return NextResponse.json({error:'Authentication required'},{status:401})
}
export const config={matcher:['/api/:path*','!/api/auth']}
