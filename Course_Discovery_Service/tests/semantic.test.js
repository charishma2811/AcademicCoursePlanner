import assert from "node:assert";
import { embedText, cosine } from "../src/embedding.js";

console.log("Running Course Discovery Service tests...");

// Test 1: embedText dimensions
const query1 = "Courses related to Artificial Intelligence";
const vector1 = embedText(query1);
assert.ok(Array.isArray(vector1), "Embedding must be an array");
assert.strictEqual(vector1.length, 64, "Embedding must be exactly 64 dimensions");

// Test 2: embedText normalization
const magnitude = Math.sqrt(vector1.reduce((sum, val) => sum + val * val, 0));
assert.ok(Math.abs(magnitude - 1.0) < 1e-4, "Embedding must be unit normalized");

// Test 3: Cosine similarity of identical vectors
const similaritySelf = cosine(vector1, vector1);
assert.ok(Math.abs(similaritySelf - 1.0) < 1e-4, "Cosine similarity with self must be 1.0");

// Test 4: Semantic concept grouping ranking
const queryAI = "artificial intelligence coding";
const queryDatabase = "database transactions sql";

const vecAI = embedText(queryAI);
const vecDatabase = embedText(queryDatabase);

const simAIDocToAIQuery = cosine(embedText("Introduction to AI and machine learning agents"), vecAI);
const simDBDocToAIQuery = cosine(embedText("Introduction to AI and machine learning agents"), vecDatabase);

assert.ok(simAIDocToAIQuery > simDBDocToAIQuery, "AI description should have higher similarity to AI query than Database query");

console.log("All Node.js tests passed successfully!");
