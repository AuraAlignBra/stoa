import { NextResponse } from 'next/server'
import { createHmac,timingSafeEqual } from 'node:crypto'
import { AUTH_PASSWORD } from '@/lib/config'
export const dynamic='force-dynamic'
const cookieName='blackforge_session'
function token(){return createHmac('sha256',AUTH_PASSWORD).update('BLACKFORGE_SESSION_V1').digest('hex')}
function valid(value:string){const expected=token();return Boolean(AUTH_PASSWORD)&&value.length===expected.length&&timingSafeEqual(Buffer.from(value),Buffer.from(expected))}
export async function GET(req:Request){const value=(req.headers.get('cookie')||'').split(';').map(x=>x.trim()).find(x=>x.startsWith(cookieName+'='))?.slice(cookieName.length+1)||'';return NextResponse.json({authenticated:valid(value),configured:Boolean(AUTH_PASSWORD)})}
export async function POST(req:Request){try{if(!AUTH_PASSWORD)return NextResponse.json({authenticated:false,error:'Set AUTH_PASSWORD before enabling dashboard access.'},{status:503});const b=await req.json();if(typeof b.password!=='string'||b.password!==AUTH_PASSWORD)return NextResponse.json({authenticated:false,error:'Invalid password'},{status:401});const res=NextResponse.json({authenticated:true});res.cookies.set(cookieName,token(),{httpOnly:true,secure:process.env.NODE_ENV==='production',sameSite:'strict',path:'/',maxAge:43200});return res}catch{return NextResponse.json({authenticated:false,error:'Invalid request'},{status:400})}}
