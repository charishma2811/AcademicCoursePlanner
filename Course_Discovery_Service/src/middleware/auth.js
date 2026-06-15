import jwt from "jsonwebtoken";
import { config } from "../config.js";
export function authenticate(req,res,next){
  const header=req.headers.authorization||"";
  if(!header.startsWith("Bearer "))return res.status(401).json({code:401,message:"Authentication required"});
  try{req.user=jwt.verify(header.slice(7),config.jwtSecret);next()}catch{return res.status(401).json({code:401,message:"Invalid or expired token"})}
}
export function allowRoles(...roles){return (req,res,next)=>roles.includes(req.user?.role)?next():res.status(403).json({code:403,message:"Insufficient role permission"})}
