import { Router } from "express";
import { authenticate, allowRoles } from "./middleware/auth.js";
import * as c from "./controller.js";
const router=Router();
router.use(authenticate);
router.get("/",c.list);router.get("/search",c.semanticSearch);router.post("/search",c.semanticSearch);router.get("/logs",allowRoles("ADMIN","ADVISOR"),c.logs);router.get("/stats",allowRoles("ADMIN","ADVISOR"),c.stats);router.get("/:id",c.getOne);
router.post("/",allowRoles("ADMIN","ADVISOR"),c.create);router.put("/:id",allowRoles("ADMIN","ADVISOR"),c.update);router.delete("/:id",allowRoles("ADMIN"),c.remove);
export default router;
