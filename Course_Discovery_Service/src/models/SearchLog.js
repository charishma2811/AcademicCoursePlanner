import mongoose from "mongoose";
const schema=new mongoose.Schema({query:{type:String,required:true},userEmail:String,resultsCount:Number,mode:String,topCourseCodes:[String],latencyMs:Number},{timestamps:true,collection:"search_logs"});
export const SearchLog=mongoose.model("SearchLog",schema);
