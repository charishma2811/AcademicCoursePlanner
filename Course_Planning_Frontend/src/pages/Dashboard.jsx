import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, getSession } from '../services/api';
import { Loader, PageHeader, Badge } from '../components/Ui';

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [mongoStats, setMongoStats] = useState(null);
  const [logs, setLogs] = useState([]);
  const role = getSession()?.user?.role;

  useEffect(() => {
    if (role === 'ADMIN') {
      Promise.all([
        api('/admin/analytics'),
        api('/knowledge/stats'),
        api('/knowledge/logs')
      ]).then(([res, mongoRes, logsRes]) => {
        setData(res.data);
        setMongoStats(mongoRes.data);
        setLogs(logsRes.data);
      }).catch(err => console.error(err));
    } else {
      api('/dashboard').then(r => setData(r.data));
    }
  }, [role]);

  if (!data) return <Loader />;

  if (role === 'ADMIN') {
    const cards = [
      ['Total courses', data.totalCourses, '▦'],
      ['Total students', data.totalStudents, '◎'],
      ['Total advisors', data.totalAdvisors, '★'],
      ['System plans', data.totalPlans, '◫'],
      ['Semantic searches', mongoStats?.semanticSearchCount || 0, '✦']
    ];

    return (
      <>
        <PageHeader
          title="System Administrator Dashboard"
          subtitle="Real-time analytics and controls across PostgreSQL and MongoDB databases."
        />
        <div className="metric-grid">
          {cards.map(([l, v, i]) => (
            <div className="metric" key={l}>
              <span>{i}</span>
              <div>
                <b>{v ?? 0}</b>
                <small>{l}</small>
              </div>
            </div>
          ))}
        </div>
        <div className="dashboard-grid">
          <div className="panel">
            <div className="panel-title">
              <div>
                <h3>Plan Status Breakdown</h3>
                <p>Status of roadmaps in the system</p>
              </div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', marginTop: '1rem' }}>
              <div className="mini-card" style={{ padding: '1rem', background: '#f8fafc', borderRadius: '8px', textAlign: 'center' }}>
                <Badge tone="submitted">SUBMITTED</Badge>
                <h4 style={{ margin: '0.5rem 0 0 0', fontSize: '1.5rem' }}>{data.submittedPlans}</h4>
              </div>
              <div className="mini-card" style={{ padding: '1rem', background: '#f8fafc', borderRadius: '8px', textAlign: 'center' }}>
                <Badge tone="approved">APPROVED</Badge>
                <h4 style={{ margin: '0.5rem 0 0 0', fontSize: '1.5rem' }}>{data.approvedPlans}</h4>
              </div>
              <div className="mini-card" style={{ padding: '1rem', background: '#f8fafc', borderRadius: '8px', textAlign: 'center' }}>
                <Badge tone="rejected">REJECTED</Badge>
                <h4 style={{ margin: '0.5rem 0 0 0', fontSize: '1.5rem' }}>{data.rejectedPlans}</h4>
              </div>
            </div>

            <h3 style={{ marginTop: '2rem' }}>Recent Semantic Searches</h3>
            <div className="table-wrap" style={{ marginTop: '1rem' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                <thead>
                  <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0' }}>
                    <th style={{ padding: '0.5rem' }}>Query</th>
                    <th style={{ padding: '0.5rem' }}>User</th>
                    <th style={{ padding: '0.5rem' }}>Results</th>
                    <th style={{ padding: '0.5rem' }}>Latency</th>
                  </tr>
                </thead>
                <tbody>
                  {logs.slice(0, 5).map((log, idx) => (
                    <tr key={idx} style={{ borderBottom: '1px solid #f1f5f9' }}>
                      <td style={{ padding: '0.5rem' }}><i>"{log.query}"</i></td>
                      <td style={{ padding: '0.5rem' }}>{log.userEmail || 'anonymous'}</td>
                      <td style={{ padding: '0.5rem' }}>{log.resultsCount}</td>
                      <td style={{ padding: '0.5rem' }}>{log.latencyMs}ms</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="panel focus-card">
            <span className="eyebrow">QUICK CONTROLS</span>
            <h3>Manage system databases</h3>
            <p>Admin tools to update metadata, modify user roles, and register new course offerings.</p>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', marginTop: '1rem' }}>
              <Link to="/students" className="btn-link" style={{ textDecoration: 'none', color: 'var(--primary)', fontWeight: 'bold' }}>👤 Manage Users & Roles →</Link>
              <Link to="/courses" className="btn-link" style={{ textDecoration: 'none', color: 'var(--primary)', fontWeight: 'bold' }}>▦ Manage Course Catalog →</Link>
              <Link to="/prerequisites" className="btn-link" style={{ textDecoration: 'none', color: 'var(--primary)', fontWeight: 'bold' }}>⇢ Manage Prerequisite Maps →</Link>
              <Link to="/knowledge" className="btn-link" style={{ textDecoration: 'none', color: 'var(--primary)', fontWeight: 'bold' }}>◇ Manage MongoDB Knowledge →</Link>
            </div>
          </div>
        </div>
      </>
    );
  }

  // STUDENT or ADVISOR Dashboard
  const cards = role === 'STUDENT'
    ? [
        ['Active courses', data.activeCourses, '▦'],
        ['My plans', data.plans, '◫'],
        ['Completed', data.completedCourses, '✓'],
        ['Approved', data.approvedPlans, '★']
      ]
    : [
        ['Active courses', data.activeCourses, '▦'],
        ['Students', data.students, '◎'],
        ['All plans', data.plans, '◫'],
        ['Awaiting review', data.submittedPlans, '★']
      ];

  return (
    <>
      <PageHeader
        title="Academic overview"
        subtitle="Live planning metrics from PostgreSQL, secured through Spring Boot."
        actions={
          <Link className="primary" to={role === 'STUDENT' ? '/planner' : '/reviews'}>
            {role === 'STUDENT' ? 'Open planner' : 'Review plans'}
          </Link>
        }
      />
      <div className="metric-grid">
        {cards.map(([l, v, i]) => (
          <div className="metric" key={l}>
            <span>{i}</span>
            <div>
              <b>{v ?? 0}</b>
              <small>{l}</small>
            </div>
          </div>
        ))}
      </div>
      <div className="dashboard-grid">
        <div className="panel">
          <div className="panel-title">
            <div>
              <h3>Recent academic plans</h3>
              <p>Status and latest activity</p>
            </div>
          </div>
          {data.recentPlans?.length ? (
            data.recentPlans.map(p => (
              <div className="plan-row" key={p.id}>
                <div className="course-icon">{p.title[0]}</div>
                <div>
                  <b>{p.title}</b>
                  <span>{p.student?.studentName || 'My plan'} · {p.items?.length || 0} courses</span>
                </div>
                <Badge tone={p.status.toLowerCase()}>{p.status}</Badge>
              </div>
            ))
          ) : (
            <p>No plans yet.</p>
          )}
        </div>
        <div className="panel focus-card">
          <span className="eyebrow">RECOMMENDED NEXT STEP</span>
          <h3>{role === 'STUDENT' ? 'Run prerequisite validation' : 'Review submitted roadmaps'}</h3>
          <p>
            {role === 'STUDENT'
              ? 'Check offering periods, credit load and prerequisite ordering before submitting your plan.'
              : 'Give clear advisor feedback and approve academically valid plans.'}
          </p>
          <Link to={role === 'STUDENT' ? '/summary' : '/reviews'}>Continue →</Link>
        </div>
      </div>
    </>
  );
}
