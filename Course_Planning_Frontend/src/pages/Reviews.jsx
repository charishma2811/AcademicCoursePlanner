import { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Badge, Loader, PageHeader, Modal } from '../components/Ui';

export default function Reviews() {
  const [plans, setPlans] = useState(null);
  const [filter, setFilter] = useState('SUBMITTED'); // 'ALL', 'SUBMITTED', 'APPROVED', 'REJECTED'
  const [selectedPlanSummary, setSelectedPlanSummary] = useState(null);
  const [summaryModal, setSummaryModal] = useState(false);

  async function load() {
    try {
      const r = await api('/plans');
      setPlans(r.data);
    } catch (err) {
      console.error(err);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function review(id, decision) {
    const comments = prompt(
      'Advisor review comments:',
      decision === 'APPROVED' ? 'Academic constraints verified and approved.' : 'Please correct prerequisite or credit imbalances.'
    );
    if (comments === null) return;
    
    try {
      await api(`/plans/${id}/review`, {
        method: 'POST',
        body: { decision, comments }
      });
      load();
      setSummaryModal(false);
    } catch (err) {
      alert(err.message);
    }
  }

  async function openFullPlan(id) {
    try {
      const res = await api(`/plans/${id}/summary`);
      setSelectedPlanSummary(res.data);
      setSummaryModal(true);
    } catch (err) {
      alert('Failed to load plan summary: ' + err.message);
    }
  }

  if (!plans) return <Loader />;

  const filteredPlans = plans.filter(p => filter === 'ALL' || p.status === filter);

  return (
    <>
      <PageHeader
        title="Advisor Plan Reviews"
        subtitle="Validate credit distributions, semester offerings, and prerequisite trees."
      />

      <div className="planner-bar" style={{ gap: '0.5rem', borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
        <button className={filter === 'SUBMITTED' ? 'primary' : ''} onClick={() => setFilter('SUBMITTED')}>
          Pending Review ({plans.filter(p => p.status === 'SUBMITTED').length})
        </button>
        <button className={filter === 'APPROVED' ? 'primary' : ''} onClick={() => setFilter('APPROVED')}>
          Approved ({plans.filter(p => p.status === 'APPROVED').length})
        </button>
        <button className={filter === 'REJECTED' ? 'primary' : ''} onClick={() => setFilter('REJECTED')}>
          Rejected ({plans.filter(p => p.status === 'REJECTED').length})
        </button>
        <button className={filter === 'ALL' ? 'primary' : ''} onClick={() => setFilter('ALL')}>
          All Plans ({plans.length})
        </button>
      </div>

      <div className="review-list" style={{ marginTop: '1.5rem' }}>
        {filteredPlans.length === 0 ? (
          <p>No plans found under this status.</p>
        ) : (
          filteredPlans.map(p => (
            <article className="review-card" key={p.id}>
              <div>
                <span className="course-code">{p.student?.registrationNumber}</span>
                <h3>{p.title}</h3>
                <p><b>Student:</b> {p.student?.studentName} · {p.student?.program}</p>
                <p style={{ marginTop: '0.25rem', fontSize: '0.85rem', color: '#64748b' }}>
                  Last updated: {new Date(p.updatedAt).toLocaleString()}
                </p>
              </div>
              <div className="review-stats">
                <span><b>{p.items?.length || 0}</b> courses planned</span>
                <span><b>{p.items?.reduce((s, i) => s + i.course.credits, 0) || 0}</b> total credits</span>
              </div>
              <Badge tone={p.status.toLowerCase()}>{p.status}</Badge>
              <div className="review-actions" style={{ gap: '0.5rem' }}>
                <button onClick={() => openFullPlan(p.id)}>Open Full Plan</button>
                {p.status === 'SUBMITTED' && (
                  <>
                    <button onClick={() => review(p.id, 'REJECTED')}>Request Revision</button>
                    <button className="primary" onClick={() => review(p.id, 'APPROVED')}>Approve</button>
                  </>
                )}
              </div>
              {p.advisorComments && (
                <div style={{ marginTop: '1rem', background: '#f8fafc', padding: '0.5rem 1rem', borderRadius: '4px', fontSize: '0.9rem' }}>
                  <strong>Latest advisor comment:</strong> <i>"{p.advisorComments}"</i>
                </div>
              )}
            </article>
          ))
        )}
      </div>

      {summaryModal && selectedPlanSummary && (
        <Modal title={`Review Roadmap: ${selectedPlanSummary.plan.title}`} onClose={() => setSummaryModal(false)}>
          <div className="summary-hero" style={{ padding: '1rem', background: '#f8fafc', borderRadius: '8px', marginBottom: '1.5rem' }}>
            <div>
              <p><b>Student:</b> {selectedPlanSummary.plan.student?.studentName} ({selectedPlanSummary.plan.student?.registrationNumber})</p>
              <p><b>Program:</b> {selectedPlanSummary.plan.student?.program} · Semester {selectedPlanSummary.plan.student?.currentSemester}</p>
            </div>
            <div>
              <b>{selectedPlanSummary.validation.totalCredits}</b>
              <span>Planned Credits</span>
            </div>
            <Badge tone={selectedPlanSummary.validation.valid ? 'approved' : 'rejected'}>
              {selectedPlanSummary.validation.valid ? 'ACADEMICALLY VALID' : 'CONSTRAINTS FAILED'}
            </Badge>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem', maxHeight: '60vh', overflowY: 'auto' }}>
            <div className="panel" style={{ margin: 0 }}>
              <h3>Semester Distribution</h3>
              {selectedPlanSummary.semesters.map(s => (
                <div className="credit-row" key={s.semester} style={{ padding: '0.25rem 0' }}>
                  <b>Sem {s.semester}</b>
                  <div style={{ flex: 1, margin: '0 0.5rem', background: '#e2e8f0', height: '8px', borderRadius: '4px', overflow: 'hidden' }}>
                    <span style={{ display: 'block', background: 'var(--primary)', height: '100%', width: `${Math.min(s.credits / 24 * 100, 100)}%` }}></span>
                  </div>
                  <strong>{s.credits}/24</strong>
                  <div style={{ fontSize: '0.8rem', color: '#64748b', marginTop: '0.25rem', paddingLeft: '0.5rem' }}>
                    {s.courses.map(i => i.course.code).join(', ') || 'No courses'}
                  </div>
                </div>
              ))}
            </div>

            <div className="panel" style={{ margin: 0 }}>
              <h3>Academic Validation Report</h3>
              {selectedPlanSummary.validation.issues.length === 0 ? (
                <div className="valid-box" style={{ background: '#ecfdf5', color: '#065f46', border: '1px solid #a7f3d0', padding: '0.75rem', borderRadius: '6px' }}>
                  ✓ All rules (prerequisite order, credit caps, offering semesters) are validated.
                </div>
              ) : (
                selectedPlanSummary.validation.issues.map((i, n) => (
                  <div className={`issue ${i.type === 'MIN_CREDITS' ? 'warning' : ''}`} key={n} style={{ borderLeft: '3px solid var(--danger)', padding: '0.5rem', background: '#fff5f5', marginBottom: '0.5rem', borderRadius: '4px' }}>
                    <b>{i.type.replaceAll('_', ' ')}</b>
                    <span style={{ display: 'block', fontSize: '0.85rem' }}>{i.message}</span>
                  </div>
                ))
              )}

              {selectedPlanSummary.plan.status === 'SUBMITTED' && (
                <div style={{ display: 'flex', gap: '0.5rem', marginTop: '2rem', borderTop: '1px solid #e2e8f0', paddingTop: '1rem' }}>
                  <button style={{ flex: 1 }} onClick={() => review(selectedPlanSummary.plan.id, 'REJECTED')}>
                    Reject / Request Rev
                  </button>
                  <button className="primary" style={{ flex: 1 }} onClick={() => review(selectedPlanSummary.plan.id, 'APPROVED')}>
                    Approve Roadmap
                  </button>
                </div>
              )}
            </div>
          </div>
        </Modal>
      )}
    </>
  );
}
