db = db.getSiblingDB("academic_course_planner");

db.course_content.createIndex({ courseCode: 1 }, { unique: true });
db.course_content.createIndex({ title: "text", summary: "text", topics: "text", keywords: "text" });
db.course_content.createIndex({ difficulty: 1, active: 1 });
db.search_logs.createIndex({ createdAt: -1 });
db.search_logs.createIndex({ userEmail: 1, createdAt: -1 });

// The Node service creates normalized 64-dimensional embeddings for every record.
// For MongoDB Atlas, create a Vector Search index named `course_embedding_index`:
// {
//   "fields": [
//     {"type":"vector","path":"embedding","numDimensions":64,"similarity":"cosine"},
//     {"type":"filter","path":"active"}
//   ]
// }
// Then set MONGO_VECTOR_SEARCH_ENABLED=true.
