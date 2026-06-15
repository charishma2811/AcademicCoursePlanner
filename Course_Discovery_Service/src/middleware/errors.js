export function notFound(req,res){res.status(404).json({code:404,message:"Route not found"})}
export function errorHandler(err,req,res,next){console.error(err);if(err?.code===11000)return res.status(409).json({code:409,message:"Course knowledge already exists for this code"});res.status(err.status||500).json({code:err.status||500,message:err.message||"Unexpected service error"})}
