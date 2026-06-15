import { useEffect, useState } from 'react';
import { api, getSession } from '../services/api';
import { Loader, PageHeader, Modal, Badge } from '../components/Ui';

export default function Students() {
  const [studentsList, setStudentsList] = useState(null);
  const [usersList, setUsersList] = useState([]);
  const [activeTab, setActiveTab] = useState('students'); // 'students' or 'users'
  const [modal, setModal] = useState(false);
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    role: 'STUDENT',
    registrationNumber: '',
    program: 'B.Tech Computer Science and Engineering',
    currentSemester: '1',
    active: 'true'
  });
  const [editingUserId, setEditingUserId] = useState(null);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  
  const user = getSession()?.user;
  const isAdmin = user?.role === 'ADMIN';

  async function load() {
    try {
      const resStud = await api('/students');
      setStudentsList(resStud.data);
      
      if (isAdmin) {
        const resUsers = await api('/admin/users');
        setUsersList(resUsers.data);
      }
    } catch (err) {
      console.error(err);
    }
  }

  useEffect(() => {
    load();
  }, [isAdmin]);

  async function saveUser(e) {
    e.preventDefault();
    setError('');
    setMessage('');
    
    try {
      if (editingUserId) {
        // Edit mode
        await api(`/admin/users/${editingUserId}`, {
          method: 'PUT',
          body: {
            fullName: form.fullName,
            role: form.role,
            active: form.active,
            password: form.password || undefined
          }
        });
        setMessage('User updated successfully');
      } else {
        // Create mode
        await api('/admin/users', {
          method: 'POST',
          body: form
        });
        setMessage('User created successfully');
      }
      setModal(false);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  function openEditModal(usr) {
    setEditingUserId(usr.id);
    setForm({
      fullName: usr.fullName,
      email: usr.email,
      password: '',
      role: usr.role,
      active: String(usr.active),
      registrationNumber: '',
      program: '',
      currentSemester: '1'
    });
    setModal(true);
  }

  function openCreateModal() {
    setEditingUserId(null);
    setForm({
      fullName: '',
      email: '',
      password: '',
      role: 'STUDENT',
      registrationNumber: '',
      program: 'B.Tech Computer Science and Engineering',
      currentSemester: '1',
      active: 'true'
    });
    setModal(true);
  }

  if (!studentsList) return <Loader />;

  return (
    <>
      <PageHeader
        title={isAdmin ? "User & Academic Directory" : "Student Profiles"}
        subtitle="Manage identities, academic plans, profiles, and security access roles."
        actions={
          isAdmin && (
            <button className="primary" onClick={openCreateModal}>
              + Add System User
            </button>
          )
        }
      />

      {message && <div className="notice success">{message}</div>}
      {error && <div className="notice error">{error}</div>}

      {isAdmin && (
        <div className="planner-bar" style={{ gap: '1rem', borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
          <button
            className={activeTab === 'students' ? 'primary' : ''}
            onClick={() => setActiveTab('students')}
          >
            Student Profiles ({studentsList.length})
          </button>
          <button
            className={activeTab === 'users' ? 'primary' : ''}
            onClick={() => setActiveTab('users')}
          >
            System Users ({usersList.length})
          </button>
        </div>
      )}

      {activeTab === 'students' ? (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Registration</th>
                <th>Student</th>
                <th>Email</th>
                <th>Program</th>
                <th>Current Semester</th>
                <th>Credit Range</th>
              </tr>
            </thead>
            <tbody>
              {studentsList.map(s => (
                <tr key={s.id}>
                  <td><b>{s.registrationNumber}</b></td>
                  <td>{s.studentName}</td>
                  <td>{s.email}</td>
                  <td>{s.program}</td>
                  <td>Semester {s.currentSemester}</td>
                  <td>{s.minimumCreditsPerSemester} – {s.maxCreditsPerSemester} credits</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Full Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {usersList.map(u => (
                <tr key={u.id}>
                  <td><b>{u.fullName}</b></td>
                  <td>{u.email}</td>
                  <td>
                    <Badge tone={u.role === 'ADMIN' ? 'rejected' : u.role === 'ADVISOR' ? 'approved' : 'draft'}>
                      {u.role}
                    </Badge>
                  </td>
                  <td>
                    <Badge tone={u.active ? 'approved' : 'rejected'}>
                      {u.active ? 'Active' : 'Suspended'}
                    </Badge>
                  </td>
                  <td>
                    <button style={{ padding: '2px 8px', fontSize: '0.8rem' }} onClick={() => openEditModal(u)}>
                      Manage / Reset PW
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {modal && (
        <Modal title={editingUserId ? "Manage User Account" : "Create System User"} onClose={() => setModal(false)}>
          <form className="modal-form" onSubmit={saveUser}>
            {error && <div className="form-error">{error}</div>}
            
            <label>
              Full Name
              <input required value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} />
            </label>
            
            {!editingUserId && (
              <label>
                Email Address
                <input required type="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} />
              </label>
            )}

            <label>
              Password {editingUserId && "(leave blank to keep current)"}
              <input required={!editingUserId} type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} />
            </label>

            <div className="form-grid">
              <label>
                Role
                <select value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}>
                  <option value="STUDENT">STUDENT</option>
                  <option value="ADVISOR">ADVISOR</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </label>
              
              <label>
                Status
                <select value={form.active} onChange={e => setForm({ ...form, active: e.target.value })}>
                  <option value="true">Active</option>
                  <option value="false">Suspended</option>
                </select>
              </label>
            </div>

            {!editingUserId && form.role === 'STUDENT' && (
              <fieldset style={{ padding: '1rem', border: '1px solid #e2e8f0', borderRadius: '6px', marginTop: '1rem' }}>
                <legend style={{ padding: '0 0.5rem', fontWeight: 'bold' }}>Student Registration Profile</legend>
                <div className="form-grid">
                  <label>
                    Registration Number
                    <input required value={form.registrationNumber} onChange={e => setForm({ ...form, registrationNumber: e.target.value })} />
                  </label>
                  <label>
                    Current Semester
                    <input type="number" min="1" max="12" required value={form.currentSemester} onChange={e => setForm({ ...form, currentSemester: e.target.value })} />
                  </label>
                </div>
                <label>
                  Program
                  <input required value={form.program} onChange={e => setForm({ ...form, program: e.target.value })} />
                </label>
              </fieldset>
            )}

            <button className="primary wide" style={{ marginTop: '1rem' }}>
              {editingUserId ? "Apply Updates" : "Create User"}
            </button>
          </form>
        </Modal>
      )}
    </>
  );
}
