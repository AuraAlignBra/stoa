import { NextResponse } from 'next/server'
import { GITHUB_TOKEN } from '@/lib/config'
import fs from 'node:fs'
import yaml from 'yaml'
import { PATHS } from '@/lib/config'
export const dynamic='force-dynamic'
export async function POST(_request:Request,{params}:{params:Promise<{name:string}>}){
 const {name}=await params
 if(!/^[a-z0-9-]{1,80}$/.test(name))return NextResponse.json({error:'Invalid skill name'},{status:400})
 if(!GITHUB_TOKEN)return NextResponse.json({error:'GITHUB_TOKEN not configured.'},{status:400})
 const repo=process.env.GITHUB_REPOSITORY||''
 if(!/^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(repo))return NextResponse.json({error:'GITHUB_REPOSITORY must be owner/repo.'},{status:400})
 try{
  const config=yaml.parse(fs.readFileSync(PATHS.stoaYml,'utf8'))
  const match=Object.entries(config.agents||{}).find(([,agent]:any)=>Array.isArray(agent.skills)&&agent.skills.includes(name))
  if(!match)return NextResponse.json({error:'Skill is not registered to an agent.'},{status:404})
  const [owner,repository]=repo.split('/')
  const ref=process.env.BLACKFORGE_AGENT_REF||'main'
  const response=await fetch('https://api.github.com/repos/'+owner+'/'+repository+'/actions/workflows/agent.yml/dispatches',{method:'POST',headers:{Authorization:'Bearer '+GITHUB_TOKEN,Accept:'application/vnd.github+json','X-GitHub-Api-Version':'2022-11-28','Content-Type':'application/json'},body:JSON.stringify({ref,inputs:{agent:match[0],skill:name}})})
  if(response.status===204)return NextResponse.json({success:true,agent:match[0],skill:name})
  return NextResponse.json({error:'GitHub workflow dispatch failed: '+response.status+' '+(await response.text()).slice(0,500)},{status:response.status})
 }catch(e){return NextResponse.json({error:e instanceof Error?e.message:'Dispatch failed'},{status:500})}
}
