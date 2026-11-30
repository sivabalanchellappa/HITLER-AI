// Vercel catch-all API function for /api/chat, /api/council, and /api/health
import 'dotenv/config';
import express from 'express';
import { chat, council } from '../server/src/ai.js';
const app = express();
app.use(express.json({ limit: '1mb' }));
app.get('/api/health', (_req, res) => res.json({ ok: true, service: 'hitler-ai-api' }));
app.post('/api/chat', async (req, res) => {
  try {
    const body = req.body || {};
    if (!body.prompt?.trim()) return res.status(400).json({ error: 'A prompt is required.' });
    res.json({ answer: await chat({ ...body, messages: body.messages || [] }) });
  } catch (error) { res.status(error.status || 500).json({ error: error.message || 'AI request failed.' }); }
});
app.post('/api/council', async (req, res) => {
  try {
    if (!req.body?.prompt?.trim()) return res.status(400).json({ error: 'A prompt is required.' });
    res.json(await council(req.body.prompt, req.body.mode));
  } catch (error) { res.status(error.status || 500).json({ error: error.message || 'Council request failed.' }); }
});
export default app;
