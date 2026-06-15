import mongoose from "mongoose";
const schema = new mongoose.Schema({
  courseCode:{type:String,required:true,unique:true,trim:true,uppercase:true,index:true},
  title:{type:String,required:true,trim:true},
  summary:{type:String,required:true,trim:true},
  topics:{type:[String],default:[]},
  keywords:{type:[String],default:[]},
  difficulty:{type:String,enum:["BEGINNER","INTERMEDIATE","ADVANCED"],default:"BEGINNER",index:true},
  department:{type:String,default:"Computer Science",index:true},
  embedding:{type:[Number],required:true,select:true},
  active:{type:Boolean,default:true,index:true},
  createdBy:{type:String,default:"system"}
},{timestamps:true,collection:"course_content"});
schema.index({title:"text",summary:"text",topics:"text",keywords:"text"});
export const CourseContent=mongoose.model("CourseContent",schema);
