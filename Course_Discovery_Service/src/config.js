import dotenv from "dotenv";
dotenv.config();
export const config = {
  port: Number(process.env.PORT || 8002),
  mongoUri: process.env.MONGODB_URI || "mongodb://localhost:27017/academic_course_planner",
  jwtSecret: process.env.JWT_SECRET || "AcademicCoursePlannerSecureJwtSecretKeyChangeThisInProduction2026!",
  frontendUrl: process.env.FRONTEND_URL || "http://localhost:5173",
  gatewayUrl: process.env.GATEWAY_URL || "http://localhost:8000",
  vectorEnabled: String(process.env.MONGO_VECTOR_SEARCH_ENABLED || "false").toLowerCase() === "true",
  vectorIndex: process.env.VECTOR_INDEX_NAME || "course_embedding_index"
};
