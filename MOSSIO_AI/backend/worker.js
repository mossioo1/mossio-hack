// MOSSIO AI backend. Configure GEMINI_API_KEY as a Worker secret.
const cors = {"Access-Control-Allow-Origin":"*","Access-Control-Allow-Methods":"GET, POST, OPTIONS","Access-Control-Allow-Headers":"Content-Type","Cache-Control":"no-store"};
function json(data,status=200){return new Response(JSON.stringify(data),{status,headers:{"Content-Type":"application/json; charset=utf-8",...cors}});}
export default {async fetch(request,env){
 const url=new URL(request.url);
 if(request.method==="OPTIONS")return new Response(null,{status:204,headers:cors});
 if(url.pathname==="/health"&&request.method==="GET")return json({ok:true,service:"MOSSIO AI",configured:Boolean(env.GEMINI_API_KEY)});
 if(url.pathname!=="/chat"||request.method!=="POST")return json({detail:"Not found"},404);
 if(!env.GEMINI_API_KEY)return json({detail:"سرور هنوز به کلید Gemini متصل نشده است."},503);
 let body;try{body=await request.json();}catch{return json({detail:"درخواست نامعتبر است."},400);}
 const message=typeof body.message==="string"?body.message.trim():"";
 if(!message)return json({detail:"پیام خالی است."},400);
 if(message.length>8000)return json({detail:"پیام بیش از حد طولانی است."},413);
 const history=Array.isArray(body.history)?body.history.slice(-20):[];
 const contents=[];
 for(const turn of history){if(!turn||typeof turn.text!=="string")continue;const text=turn.text.slice(0,8000);if(!text.trim())continue;contents.push({role:turn.role==="assistant"||turn.role==="model"?"model":"user",parts:[{text}]});}
 contents.push({role:"user",parts:[{text:message}]});
 try{
  const response=await fetch("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",{method:"POST",headers:{"Content-Type":"application/json","x-goog-api-key":env.GEMINI_API_KEY},body:JSON.stringify({systemInstruction:{parts:[{text:"You are MOSSIO AI, a helpful, accurate assistant. Reply in the user's language, normally Persian. Be clear and honest about limitations."}]},contents,generationConfig:{temperature:0.7,maxOutputTokens:2048}})});
  const result=await response.json();
  if(!response.ok){const msg=result?.error?.message||"Gemini API request failed";return json({detail:"خطا از سمت Gemini: "+msg},response.status===429?429:502);}
  const reply=(result?.candidates?.[0]?.content?.parts||[]).map(p=>p.text||"").join("").trim();
  if(!reply)return json({detail:"Gemini پاسخی برنگرداند."},502);
  return json({reply});
 }catch{return json({detail:"ارتباط با سرویس Gemini برقرار نشد."},502);}
}};
