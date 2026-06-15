const DIMENSIONS=64;

const CONCEPT_GROUPS=[
  ['ai','artificial','intelligence','intelligent','agents','planning','heuristic'],
  ['ml','machine','learning','prediction','predictive','classification','regression'],
  ['coding','code','programming','programmer','software','development'],
  ['beginner','introductory','foundation','fundamentals','basic'],
  ['database','data','sql','postgresql','relational','transactions','indexing'],
  ['backend','api','server','spring','node','microservices'],
  ['frontend','react','interface','web','ui'],
  ['algorithm','algorithms','dsa','structures','trees','graphs','complexity'],
  ['cloud','distributed','docker','containers','scalability','devops'],
  ['mathematics','math','logic','sets','combinatorics','discrete']
];

const expansion=new Map();
for(const group of CONCEPT_GROUPS){for(const token of group)expansion.set(token,group)}

function hashToken(token){let h=2166136261;for(let i=0;i<token.length;i++){h^=token.charCodeAt(i);h=Math.imul(h,16777619)}return h>>>0}

export function embedText(text){
  const vector=Array(DIMENSIONS).fill(0);
  const raw=String(text||'').toLowerCase().replace(/[^a-z0-9+#. ]/g,' ').split(/\s+/).filter(Boolean);
  const weighted=[];
  for(const token of raw){weighted.push([token,1.0]);for(const related of expansion.get(token)||[])if(related!==token)weighted.push([related,0.32])}
  for(const [token,weight] of weighted){const h=hashToken(token);const i=h%DIMENSIONS;const sign=(h&1)===0?1:-1;vector[i]+=sign*weight*(1+Math.min(token.length,12)/12)}
  const norm=Math.sqrt(vector.reduce((s,v)=>s+v*v,0))||1;
  return vector.map(v=>Number((v/norm).toFixed(8)));
}

export function contentText(doc){return [doc.courseCode,doc.title,doc.summary,...(doc.topics||[]),...(doc.keywords||[]),doc.difficulty,doc.department].join(' ')}
export function cosine(a,b){let dot=0,na=0,nb=0;for(let i=0;i<Math.min(a.length,b.length);i++){dot+=a[i]*b[i];na+=a[i]*a[i];nb+=b[i]*b[i]}return na&&nb?dot/(Math.sqrt(na)*Math.sqrt(nb)):0}
