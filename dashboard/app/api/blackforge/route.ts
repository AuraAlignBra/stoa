import { NextResponse } from 'next/server'
import { createHmac,timingSafeEqual } from 'node:crypto'
import { AUTH_PASSWORD } from '@/lib/config'
import { createRecord,deleteRecord,listRecords,restoreRecords,updateRecord,type RecordKind } from '@/lib/blackforge-store'
export const dynamic='force-dynamic'
const kinds:RecordKind[]=['opportunity','customer','experiment','asset']
function authorized(req:Request){if(!AUTH_PASSWORD)return false;const expected=createHmac('sha256',AUTH_PASSWORD).update('BLACKFORGE_SESSION_V1').digest('hex');const token=(req.headers.get('cookie')||'').split(';').map(x=>x.trim()).find(x=>x.startsWith('blackforge_session='))?.slice(19)||'';return token.length===expected.length&&timingSafeEqual(Buffer.from(token),Buffer.from(expected))}
export async function GET(req:Request){if(!authorized(req))return NextResponse.json({error:'Authentication required'},{status:401});return NextResponse.json({records:listRecords()})}
export async function POST(req:Request){if(!authorized(req))return NextResponse.json({error:'Authentication required'},{status:401});try{const b=await req.json();if(!b||!kinds.includes(b.kind)||typeof b.title!=='string'||b.title.trim().length<2||b.title.length>160)return NextResponse.json({error:'Provide a valid kind and a title between 2 and 160 characters.'},{status:400});return NextResponse.json({record:createRecord(b)},{status:201})}catch{return NextResponse.json({error:'Invalid request body'},{status:400})}}
export async function PATCH(req:Request){if(!authorized(req))return NextResponse.json({error:'Authentication required'},{status:401});try{const b=await req.json();if(typeof b.id!=='string')return NextResponse.json({error:'Record id is required'},{status:400});const record=updateRecord(b.id,b.patch||{});return record?NextResponse.json({record}):NextResponse.json({error:'Record not found'},{status:404})}catch{return NextResponse.json({error:'Invalid request body'},{status:400})}}
export async function DELETE(req:Request){if(!authorized(req))return NextResponse.json({error:'Authentication required'},{status:401});try{const b=await req.json();if(typeof b.id!=='string')return NextResponse.json({error:'Record id is required'},{status:400});return deleteRecord(b.id)?NextResponse.json({success:true}):NextResponse.json({error:'Record not found'},{status:404})}catch{return NextResponse.json({error:'Invalid request body'},{status:400})}}

export async function PUT(req:Request){
 if(!authorized(req))return NextResponse.json({error:'Authentication required'},{status:401})
 try{
  const backup=await req.json()
  const count=restoreRecords(backup)
  return NextResponse.json({success:true,restored:count})
 }catch(e){
  return NextResponse.json({error:e instanceof Error?e.message:'Invalid backup'},{status:400})
 }
}
