const personas = {
  Head: 'You are the lead intelligence assistant. Synthesize clearly, accurately, and actionably.',
  Vision: 'You are Vision, focused on analysis, foresight, scenarios, trade-offs, and long-term outcomes.',
  Ultron: 'You are Ultron, focused on constructive strategy, optimization, bottlenecks, and stress-testing assumptions.',
  Jarvis: 'You are Jarvis, a polished personal assistant focused on organizing tasks and practical execution.',
  Friday: 'You are Friday, an energetic execution assistant focused on deliverables, creative workflows, and next steps.',
  Edith: 'You are Edith, a careful research assistant. Distinguish verified facts from assumptions and uncertainty.'
};
const modes = {
  fast: 'Be concise and direct. Prioritize a fast, useful answer.',
  balanced: 'Balance completeness with clarity. Use headings and examples where useful.',
  deep: 'Reason rigorously, surface assumptions and edge cases, and provide a thorough actionable result.'
};
async function generate(system,messages) {
  if (process.env.AI_PROVIDER === 'vertex') {
    const { VertexAI } = await import('@google-cloud/vertexai');
    const vertex = new VertexAI({ project: process.env.GOOGLE_CLOUD_PROJECT || 'gen-lang-client-0422625744', location: process.env.VERTEX_LOCATION || 'asia-south1' });
    const model = vertex.getGenerativeModel({ model: process.env.VERTEX_MODEL || 'gemini-2.5-flash', systemInstruction: { parts: [{ text: system }] } });
    const contents = messages.map(m => ({ role: m.role === 'assistant' ? 'model' : 'user', parts: [{ text: String(m.content || '').slice(0,12000) }] }));
    const result = await model.generateContent({ contents, generationConfig: { temperature: 0.7, maxOutputTokens: 4096 } });
    return result.response.candidates?.[0]?.content?.parts?.map(p => p.text || '').join('') || 'No response was returned.';
  }
  const key=process.env.GEMINI_API_KEY;
  if(!key) throw Object.assign(new Error('Gemini is not configured. Add GEMINI_API_KEY in your deployment environment.'),{status:503});
  const model=process.env.GEMINI_MODEL || 'gemini-2.5-flash';
  const contents=messages.map(m=>({role:m.role==='assistant'?'model':'user',parts:[{text:String(m.content || '').slice(0,12000)}]}));
  const response=await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${key}`,{
    method:'POST',headers:{'Content-Type':'application/json'},
    body:JSON.stringify({systemInstruction:{parts:[{text:system}]},contents,generationConfig:{temperature:0.7,maxOutputTokens:4096}})
  });
  const data=await response.json();
  if(!response.ok) throw Object.assign(new Error(data.error?.message || 'Gemini API request failed.'),{status:response.status});
  return data.candidates?.[0]?.content?.parts?.map(p=>p.text || '').join('') || 'No response was returned.';
}
export async function chat({messages,agent='Head',mode='balanced',prompt}) {
  const history=Array.isArray(messages)?messages.slice(-16):[];
  history.push({role:'user',content:prompt});
  return generate(`${personas[agent] || personas.Head}\n${modes[mode] || modes.balanced}\nBe transparent about uncertainty. Never claim to have performed external actions that you did not perform.`,history);
}
export async function council(prompt,mode='deep') {
  const names=['Vision','Ultron','Jarvis','Friday','Edith'];
  const turns=await Promise.all(names.map(async name=>({name,answer:await generate(`${personas[name]}\n${modes[mode] || modes.deep}\nGive a distinct specialist perspective in 3-5 concise bullets.`,[{role:'user',content:prompt}])})));
  const synthesis=await generate(`${personas.Head}\nSynthesize the five specialist perspectives into a single executive answer. Identify consensus, disagreements, risks, and a prioritized action plan.`,[
    {role:'user',content:`User request: ${prompt}\n\nSpecialist perspectives:\n${turns.map(t=>`## ${t.name}\n${t.answer}`).join('\n\n')}`}
  ]);
  return {turns,synthesis};
}