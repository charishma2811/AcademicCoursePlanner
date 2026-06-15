export function PageHeader({title,subtitle,actions}){return <div className="page-header"><div><h2>{title}</h2><p>{subtitle}</p></div><div className="actions">{actions}</div></div>}
export function Loader(){return <div className="loader"><span></span>Loading academic data…</div>}
export function Notice({type='info',children}){return <div className={`notice ${type}`}>{children}</div>}
export function Empty({title='Nothing here yet',text='Create the first record to get started.'}){return <div className="empty"><div>◌</div><h3>{title}</h3><p>{text}</p></div>}
export function Modal({title,onClose,children}){return <div className="modal-backdrop" onMouseDown={onClose}><div className="modal" onMouseDown={e=>e.stopPropagation()}><div className="modal-head"><h3>{title}</h3><button onClick={onClose}>×</button></div>{children}</div></div>}
export function Badge({children,tone=''}){return <span className={`badge ${tone}`}>{children}</span>}
