import { execFileSync } from "node:child_process";
import { readdirSync, statSync } from "node:fs";
import { join } from "node:path";
const files=[];
function walk(dir){for(const entry of readdirSync(dir)){const p=join(dir,entry);if(statSync(p).isDirectory())walk(p);else if(p.endsWith('.js')||p.endsWith('.mjs'))files.push(p)}}
walk('src');
for(const file of files)execFileSync(process.execPath,['--check',file],{stdio:'inherit'});
console.log(`Syntax check passed for ${files.length} files.`);
