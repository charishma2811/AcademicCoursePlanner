import mongoose from "mongoose";
const schema = new mongoose.Schema({
  courseCode: { type: String, required: true, unique: true, index: true, uppercase: true, trim: true },
  embedding: { type: [Number], required: true }
}, { timestamps: true, collection: "course_embeddings" });

export const CourseEmbedding = mongoose.model("CourseEmbedding", schema);
