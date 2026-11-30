// Vercel Node serverless entrypoint
import 'dotenv/config';
import express from 'express';
import { chat, council } from '../server/src/ai.js';
import { initializeApp, applicationDefault, getApps } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
if (!getApps().length) initializeApp({ credential: applicationDefault(), projectId: process.env.GOOGLE_CLOUD_PROJECT || 'gen-lang-client-0422625744' });
async function requireUser(req,res,next){try{const token=(req.headers.authorization||'').replace(/^Bearer\s+/i,'');if(!token)return res.status(401).json({error:'Sign in is required.'});req.firebaseUser=await getAuth().verifyIdToken(token);next();}catch{return res.status(401).json({error:'Your session is invalid or expired.'});}}
const app=express();
app.use(express.json({limit:'1mb'}));
app.get('/api/health',(_req,res)=>res.json({ok:true,service:'hitler-ai-api'}));
app.post('/api/chat',requireUser,async(req,res)=>{try{const b=req.body||{};if(!b.prompt?.trim())return res.status(400).json({error:'A prompt is required.'});res.json({answer:await chat({...b,messages:b.messages||[]})});}catch(e){res.status(e.status||500).json({error:e.message});}});
app.post('/api/council',requireUser,async(req,res)=>{try{if(!req.body?.prompt?.trim())return res.status(400).json({error:'A prompt is required.'});res.json(await council(req.body.prompt,req.body.mode));}catch(e){res.status(e.status||500).json({error:e.message});}});
export default app;