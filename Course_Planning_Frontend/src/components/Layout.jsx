import { NavLink,Outlet,useNavigate } from 'react-router-dom';
import { clearSession,getSession } from '../services/api';

const common=[['/','Overview','⌂'],['/courses','Course Catalog','▦'],['/discover','Semantic Discovery','✦'],['/prerequisites','Prerequisites','⇢']];
const studentNav=[['/planner','Semester Planner','◫'],['/summary','Plan Summary','≡'],['/completed','Completed Courses','✓']];
const staffNav=[['/reviews','Plan Reviews','★'],['/knowledge','Course Knowledge','◇'],['/students','Students','◎']];

export default function Layout(){
  const navigate=useNavigate();
  const session=getSession();
  const role=session?.user?.role;
  const nav=role==='STUDENT'?[...common.slice(0,2),...studentNav,...common.slice(2)]:[...common,...staffNav];
  function logout(){clearSession();navigate('/login')}
  return <div className="shell"><aside className="sidebar"><div className="brand"><div className="brandmark">A</div><div><strong>Academic Planner</strong><span>Course intelligence</span></div></div><nav>{nav.map(([to,label,icon])=><NavLink key={to} to={to} end={to==='/'} className={({isActive})=>isActive?'active':''}><span>{icon}</span>{label}</NavLink>)}</nav><div className="profile"><div className="avatar">{session?.user?.fullName?.[0]||'U'}</div><div><strong>{session?.user?.fullName}</strong><span>{role}</span></div><button onClick={logout} title="Sign out">↗</button></div></aside><main className="main"><header className="topbar"><div><span className="eyebrow">PS-01 · Distributed academic planning</span><h1>Plan smarter. Graduate confidently.</h1></div><div className="status"><i></i> Secure workspace</div></header><section className="content"><Outlet/></section></main></div>
}
