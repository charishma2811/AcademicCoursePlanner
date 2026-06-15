import { CourseContent } from "./models/CourseContent.js";
import { SearchLog } from "./models/SearchLog.js";
import { CourseEmbedding } from "./models/CourseEmbedding.js";
import { config } from "./config.js";
import { cosine, contentText, embedText } from "./embedding.js";

function normalize(body){return {
 courseCode:String(body.courseCode||"").trim().toUpperCase(),title:String(body.title||"").trim(),summary:String(body.summary||"").trim(),
 topics:Array.isArray(body.topics)?body.topics.map(String):[],keywords:Array.isArray(body.keywords)?body.keywords.map(String):[],
 difficulty:String(body.difficulty||"BEGINNER").toUpperCase(),department:String(body.department||"Computer Science").trim(),
 active:body.active!==false
}}
function validate(input){if(!input.courseCode||!input.title||!input.summary){const e=new Error("courseCode, title and summary are required");e.status=400;throw e}}
export async function list(req,res){const filter={};if(req.query.active!=="false")filter.active=true;if(req.query.difficulty)filter.difficulty=String(req.query.difficulty).toUpperCase();const docs=await CourseContent.find(filter).sort({courseCode:1}).lean();res.json({code:200,data:docs})}
export async function getOne(req,res){const doc=await CourseContent.findById(req.params.id).lean();if(!doc)return res.status(404).json({code:404,message:"Course knowledge not found"});res.json({code:200,data:doc})}
export async function create(req,res){const input=normalize(req.body);validate(input);input.embedding=embedText(contentText(input));input.createdBy=req.user?.sub||req.user?.email||"staff";const doc=await CourseContent.create(input);await CourseEmbedding.findOneAndUpdate({courseCode:input.courseCode},{embedding:input.embedding},{upsert:true,new:true});res.status(201).json({code:201,message:"Course knowledge created",data:doc})}
export async function update(req,res){const input=normalize(req.body);validate(input);input.embedding=embedText(contentText(input));const doc=await CourseContent.findByIdAndUpdate(req.params.id,input,{new:true,runValidators:true});if(!doc)return res.status(404).json({code:404,message:"Course knowledge not found"});await CourseEmbedding.findOneAndUpdate({courseCode:input.courseCode},{embedding:input.embedding},{upsert:true,new:true});res.json({code:200,message:"Course knowledge updated",data:doc})}
export async function remove(req,res){const doc=await CourseContent.findByIdAndUpdate(req.params.id,{active:false},{new:true});if(!doc)return res.status(404).json({code:404,message:"Course knowledge not found"});res.json({code:200,message:"Course knowledge archived"})}
async function atlasSearch(vector,limit){return CourseContent.aggregate([{$vectorSearch:{index:config.vectorIndex,path:"embedding",queryVector:vector,numCandidates:Math.max(limit*10,50),limit,filter:{active:true}}},{$project:{courseCode:1,title:1,summary:1,topics:1,keywords:1,difficulty:1,department:1,score:{$meta:"vectorSearchScore"}}}])}
async function localSearch(vector,limit){const docs=await CourseContent.find({active:true}).lean();return docs.map(d=>({...d,score:Number(cosine(vector,d.embedding||[]).toFixed(6))})).sort((a,b)=>b.score-a.score).slice(0,limit)}
export async function semanticSearch(req,res){const started=Date.now();const query=String(req.body?.query||req.query.q||"").trim();const limit=Math.min(Math.max(Number(req.body?.limit||req.query.limit||8),1),20);if(query.length<2)return res.status(400).json({code:400,message:"Query must contain at least 2 characters"});const vector=embedText(query);let mode="LOCAL_COSINE_FALLBACK",results;
 if(config.vectorEnabled){try{results=await atlasSearch(vector,limit);mode="MONGODB_ATLAS_VECTOR_SEARCH"}catch(err){console.warn("Vector search unavailable, using local cosine fallback:",err.message);results=await localSearch(vector,limit)}}else results=await localSearch(vector,limit);
 await SearchLog.create({query,userEmail:req.user?.sub||req.user?.email,resultsCount:results.length,mode,topCourseCodes:results.slice(0,5).map(r=>r.courseCode),latencyMs:Date.now()-started});
 res.json({code:200,query,mode,dimensions:vector.length,data:results,guidance:"Results are ranked by semantic similarity, not exact keyword matching."})}
export async function logs(req,res){const docs=await SearchLog.find().sort({createdAt:-1}).limit(100).lean();res.json({code:200,data:docs})}
export async function stats(req,res){try{const count=await SearchLog.countDocuments();res.json({code:200,data:{semanticSearchCount:count}})}catch(err){res.status(500).json({code:500,message:err.message})}}
